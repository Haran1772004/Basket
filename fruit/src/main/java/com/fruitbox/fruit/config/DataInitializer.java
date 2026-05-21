package com.fruitbox.fruit.config;

import com.fruitbox.fruit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initializes default data on application startup.
 * This component ensures that an admin user is created if one doesn't already exist.
 */
@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Value("${admin.email:admin@fruitbox.com}")
    private String adminEmail;

    @Value("${admin.password:admin@123}")
    private String adminPassword;

    @Value("${admin.first-name:Admin}")
    private String adminFirstName;

    @Value("${admin.last-name:User}")
    private String adminLastName;

    @Value("${admin.initialization.enabled:true}")
    private boolean adminInitializationEnabled;

    /**
     * Run initialization on application startup
     */
    @Override
    public void run(String... args) throws Exception {
        if (!adminInitializationEnabled) {
            log.info("Admin initialization is disabled");
            return;
        }

        log.info("Starting data initialization...");
        initializeAdminUser();
        log.info("Data initialization completed successfully");
    }

    /**
     * Initialize default admin user
     */
    private void initializeAdminUser() {
        try {
            userService.createAdminUser(adminEmail, adminPassword, adminFirstName, adminLastName);
            log.info("Admin user initialized with email: {}", adminEmail);
        } catch (Exception e) {
            log.error("Error initializing admin user", e);
        }
    }
}
