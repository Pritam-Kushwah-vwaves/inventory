package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.Repository.InventoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sends email to the location manager when inventory first drops to low stock, and optional
 * repeat reminders while stock stays low (see {@code app.notify.low-stock.reminder-interval-hours}).
 * Configure {@code Location.managerEmail} for the recipient.
 */
@Service
@Slf4j
public class LowStockNotificationService {

    private final JavaMailSender mailSender;
    private final InventoryRepository inventoryRepository;
    private final boolean notificationsEnabled;
    private final String mailFrom;
    private final int reminderIntervalHours;

    public LowStockNotificationService(
            @Autowired(required = false) JavaMailSender mailSender,
            InventoryRepository inventoryRepository,
            @Value("${app.notify.low-stock.enabled:false}") boolean notificationsEnabled,
            @Value("${spring.mail.username:}") String mailFrom,
            @Value("${app.notify.low-stock.reminder-interval-hours:24}") int reminderIntervalHours) {
        this.mailSender = mailSender;
        this.inventoryRepository = inventoryRepository;
        this.notificationsEnabled = notificationsEnabled;
        this.mailFrom = mailFrom;
        this.reminderIntervalHours = reminderIntervalHours > 0 ? reminderIntervalHours : 24;
    }

    /**
     * @param wasLowStockBefore true if the row was already at or below reorder point before this change
     */
    public void notifyIfNewlyLowStock(Inventory inventory, boolean wasLowStockBefore) {
        log.debug("notifyIfNewlyLowStock: inventory id {}, wasLowStockBefore {}, isLowStock {}",
                inventory.getId(), wasLowStockBefore, inventory.isLowStock());
        if (!notificationsEnabled || wasLowStockBefore || !inventory.isLowStock()) {
            if (notificationsEnabled && wasLowStockBefore && inventory.isLowStock()) {
                log.debug("Skipping initial low-stock mail: already low before this update (inventory id {})",
                        inventory.getId());
            }
            return;
        }
        if (trySendEmail(inventory, false)) {
            markNotifiedAt(inventory.getId(), LocalDateTime.now());
        }
    }

    /**
     * Clears the reminder clock when stock is back above the reorder point so the next dip is treated fresh.
     */
    public void clearLowStockNotifiedIfRecovered(Inventory inventory) {
        if (inventory == null || inventory.getId() == null) {
            return;
        }
        if (!inventory.isLowStock() && inventory.getLastLowStockNotifiedAt() != null) {
            inventory.setLastLowStockNotifiedAt(null);
            inventoryRepository.save(inventory);
            log.debug("Cleared LOW_STOCK_NOTIFIED_AT for inventory id {} (stock recovered)", inventory.getId());
        }
    }

    /**
     * Called on a schedule: still-low rows whose last notification is older than the configured interval.
     */
    @Transactional
    public void sendDueLowStockReminders() {
        if (!notificationsEnabled) {
            return;
        }
        if (mailSender == null) {
            log.warn("Low stock reminders skipped: JavaMailSender not configured");
            return;
        }
        LocalDateTime threshold = LocalDateTime.now().minusHours(reminderIntervalHours);
        List<Inventory> due = inventoryRepository.findLowStockNeedingReminder(threshold);
        if (due.isEmpty()) {
            log.debug("Low stock reminder job: no rows due (threshold {})", threshold);
            return;
        }
        log.info("Low stock reminder job: {} row(s) due for reminder (last notified before {})", due.size(), threshold);
        for (Inventory row : due) {
            if (!row.isLowStock()) {
                continue;
            }
            if (trySendEmail(row, true)) {
                markNotifiedAt(row.getId(), LocalDateTime.now());
            }
        }
    }

    private void markNotifiedAt(Long inventoryId, LocalDateTime at) {
        inventoryRepository.findById(inventoryId).ifPresent(inv -> {
            inv.setLastLowStockNotifiedAt(at);
            inventoryRepository.save(inv);
        });
    }

    /**
     * @return true if mail was sent successfully
     */
    private boolean trySendEmail(Inventory inventory, boolean reminder) {
        if (mailSender == null) {
            log.warn("Low stock for inventory id {} but JavaMailSender is not configured (set spring.mail.host).",
                    inventory.getId());
            return false;
        }

        Location location = inventory.getLocation();
        Product product = inventory.getProduct();
        if (location == null || product == null) {
            log.debug("Skipping low stock mail: missing location or product on inventory id {}", inventory.getId());
            return false;
        }

        String to = location.getManagerEmail();
        if (!StringUtils.hasText(to)) {
            log.debug("Skipping low stock mail: no manager email for location {} ({})",
                    location.getId(), location.getName());
            return false;
        }

        int onHand = inventory.getQuantityOnHand() != null ? inventory.getQuantityOnHand() : 0;
        int reorder = inventory.getReorderPoint() != null ? inventory.getReorderPoint() : 0;

        SimpleMailMessage message = new SimpleMailMessage();
        if (StringUtils.hasText(mailFrom)) {
            message.setFrom(mailFrom);
        }
        message.setTo(to.trim());
        String subjectPrefix = reminder ? "Reminder: Low stock (still low after " + reminderIntervalHours + "h): "
                : "Low stock: ";
        message.setSubject(subjectPrefix + product.getName() + " at " + location.getName());
        message.setText(buildBody(product, location, onHand, reorder, reminder, reminderIntervalHours));

        try {
            mailSender.send(message);
            log.info("{}low stock notification sent to {} for product {} (SKU {}) at {} (inventory id {})",
                    reminder ? "Repeat " : "", to, product.getName(), product.getSku(), location.getName(), inventory.getId());
            return true;
        } catch (Exception e) {
            log.error("Failed to send low stock email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    private static String buildBody(Product product, Location location, int onHand, int reorder,
                                      boolean reminder, int reminderHours) {
        String intro = reminder
                ? ("This is a follow-up: stock is still at or below the reorder point more than " + reminderHours
                + " hours after the previous alert.\n\n")
                : "";
        return intro + """
                Please restock the following item.

                Product: %s
                SKU: %s
                Location: %s (%s)
                Quantity on hand: %d
                Reorder point: %d

                """.formatted(
                product.getName(),
                product.getSku() != null ? product.getSku() : "—",
                location.getName(),
                location.getLocationCode() != null ? location.getLocationCode() : "—",
                onHand,
                reorder);
    }
}
