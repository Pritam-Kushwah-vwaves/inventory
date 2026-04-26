package com.smartretail.smart_retail_inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for SmartRetail Inventory Management System.
 *
 * @author Pritam Kushwah
 * @version 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.smartretail")
@EnableJpaAuditing
public class SmartRetailInvetoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartRetailInvetoryApplication.class, args);

        System.out.println("\n===========================================");
        System.out.println("SmartRetail Inventory Management System");
        System.out.println("Application Started Successfully!");
        System.out.println("===========================================");
        System.out.println("API Documentation: http://localhost:8081/swagger-ui/index.html");
        System.out.println("Database: MySQL (inventory_db)");
        System.out.println("===========================================\n");
    }

}
