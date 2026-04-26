package com.smartretail.smart_retail_inventory.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Sends repeat low-stock emails when stock stays low longer than {@code app.notify.low-stock.reminder-interval-hours}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.notify.low-stock.enabled", havingValue = "true")
public class LowStockReminderScheduler {

    private final LowStockNotificationService lowStockNotificationService;

    @Value("${app.notify.low-stock.reminder-enabled:true}")
    private boolean reminderEnabled;

    /**
     * Hourly check is enough for day-scale reminders; adjust via {@code app.notify.low-stock.reminder-cron}.
     */
    @Scheduled(cron = "${app.notify.low-stock.reminder-cron:0 0 * * * *}")
    public void runLowStockReminders() {
        if (!reminderEnabled) {
            return;
        }
        try {
            lowStockNotificationService.sendDueLowStockReminders();
        } catch (Exception e) {
            log.error("Low stock reminder job failed: {}", e.getMessage());
        }
    }
}
