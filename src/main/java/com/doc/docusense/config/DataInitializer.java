package com.doc.docusense.config;

import com.doc.docusense.commons.User;
import com.doc.docusense.commons.Dept;
import com.doc.docusense.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserService userService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeAdminUser();
    }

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
                adminUser.setHashPassword("$2a$12$xn62ejesa6jPepiu61ZrgeF5w0H6E12jg6IJNRgfe784MW/7TJ40y");
                adminUser.setAdmin(true);
                adminUser.setVerified(true);
                adminUser.setVerificationToken("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQHMiLCJpYXQiOjE3NDczMTk2NzUsImV4cCI6MTc0NzQwNjA3NX0.nUeEgUT_gKjlDXPo8b9hU9KZRML77Fvd5jbRHhU_COMPLETE_TOKEN_HERE");
                adminUser.setActive(true);
                adminUser.setCanMW(true);

                userService.saveUser(adminUser);
                logger.info("Admin user created successfully with email: admin@docusense.com");
            } else {
                logger.info("Admin user already exists, skipping creation");
            }
        } catch (Exception e) {
            logger.error("Error creating admin user: ", e);
        }
    }
}