package com.doc.docusense.config;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserService userService;

    /**
     * Entry point that runs after the application context has loaded.
     *
     * @param args Incoming application arguments
     * @throws Exception if the initialization fails
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeAdminUser();
    }

    /**
     * Initializes a default admin user if none exists in the system
     * This method checks if an admin with the email admin@docusense.com exists.
     * In case it does not, it then creates a new admin user with the predefined credentials and other properties of the admin.
     */
    @Transactional
    protected void initializeAdminUser() {
        try {
            // Check if admin user already exists
            if (userService.findByEmail("admin@docusense.com").isEmpty()) {
                User adminUser = new User();
                // Remove the explicit ID setting
                // Let JPA/Hibernate handle ID generation
                adminUser.setEmail("admin@docusense.com");
                adminUser.setFirstName("System");
                adminUser.setSurname("Administrator");
                adminUser.setPhoneNumber("+1234567890");
                adminUser.setOfficeLocation("Head Office");
                adminUser.setDept(Dept.LEGAL);
                adminUser.setCompanyRole("System Administrator");
                adminUser.setHashPassword("$2a$10$.H0TQTQN3r5t/UYX/.AYw.Gplx2uyBHYJ4yFX5EFAWyEtQuGJi9we");
                adminUser.setAdmin(true);
                adminUser.setVerified(true);
                adminUser.setActive(true);
                adminUser.setCanMW(true);

                userService.update(adminUser);
                logger.info("Admin user created successfully with email: admin@docusense.com");
            } else {
                logger.info("Admin user already exists, skipping creation");
            }
        } catch (Exception e) {
            logger.error("Error creating admin user: ", e);
        }
    }

}