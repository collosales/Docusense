package com.doc.docusense;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocusenseApplicationTest {

    @Test
    void testMainMethod() {
        // Mock SpringApplication.run() to avoid actually starting the application
        try (MockedStatic<SpringApplication> mockedSpringApplication = Mockito.mockStatic(SpringApplication.class)) {
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            mockedSpringApplication.when(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                any(String[].class)
            )).thenReturn(mockContext);

            // Test the main method
            String[] args = {"--spring.profiles.active=test"};
            DocusenseApplication.main(args);

            // Verify SpringApplication.run was called with correct parameters
            mockedSpringApplication.verify(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                eq(args)
            ), times(1));
        }
    }

    @Test
    void testApplicationAnnotations() {
        // Test that the class has the required annotations
        Class<DocusenseApplication> clazz = DocusenseApplication.class;

        // Verify @SpringBootApplication annotation
        SpringBootApplication springBootApp = clazz.getAnnotation(SpringBootApplication.class);
        assertNotNull(springBootApp, "Class should have @SpringBootApplication annotation");

        // Verify excluded configurations
        Class<?>[] excludedClasses = springBootApp.exclude();
        assertEquals(2, excludedClasses.length, "Should exclude 2 auto-configuration classes");
        assertTrue(containsClass(excludedClasses, SecurityAutoConfiguration.class),
            "Should exclude SecurityAutoConfiguration");
        assertTrue(containsClass(excludedClasses, UserDetailsServiceAutoConfiguration.class),
            "Should exclude UserDetailsServiceAutoConfiguration");

        // Verify @EntityScan annotation
        EntityScan entityScan = clazz.getAnnotation(EntityScan.class);
        assertNotNull(entityScan, "Class should have @EntityScan annotation");
        String[] basePackages = entityScan.basePackages();
        assertEquals(1, basePackages.length, "Should have one base package for entity scan");
        assertEquals("com.doc.docusense.commons", basePackages[0],
            "Entity scan should target commons package");

        // Verify @EnableJpaRepositories annotation
        EnableJpaRepositories jpaRepos = clazz.getAnnotation(EnableJpaRepositories.class);
        assertNotNull(jpaRepos, "Class should have @EnableJpaRepositories annotation");
        String[] repoPackages = jpaRepos.value();
        assertEquals(1, repoPackages.length, "Should have one repository package");
        assertEquals("com.doc.docusense.repos", repoPackages[0],
            "JPA repositories should target repos package");
    }

    @Test
    void testConstructor() {
        // Test that the class can be instantiated (covers implicit constructor)
        DocusenseApplication app = new DocusenseApplication();
        assertNotNull(app, "Should be able to create instance of DocusenseApplication");
    }

    @Test
    void testMainMethodWithNullArgs() {
        // Test main method with null arguments
        try (MockedStatic<SpringApplication> mockedSpringApplication = Mockito.mockStatic(SpringApplication.class)) {
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            mockedSpringApplication.when(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                any()
            )).thenReturn(mockContext);

            // Test with null args
            DocusenseApplication.main(null);

            // Verify SpringApplication.run was called
            mockedSpringApplication.verify(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                eq((String[]) null)
            ), times(1));
        }
    }

    @Test
    void testMainMethodWithEmptyArgs() {
        // Test main method with empty arguments
        try (MockedStatic<SpringApplication> mockedSpringApplication = Mockito.mockStatic(SpringApplication.class)) {
            ConfigurableApplicationContext mockContext = mock(ConfigurableApplicationContext.class);

            mockedSpringApplication.when(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                any(String[].class)
            )).thenReturn(mockContext);

            // Test with empty args
            String[] emptyArgs = {};
            DocusenseApplication.main(emptyArgs);

            // Verify SpringApplication.run was called
            mockedSpringApplication.verify(() -> SpringApplication.run(
                eq(DocusenseApplication.class),
                eq(emptyArgs)
            ), times(1));
        }
    }

    // Helper method to check if array contains a specific class
    private boolean containsClass(Class<?>[] classes, Class<?> targetClass) {
        for (Class<?> clazz : classes) {
            if (clazz.equals(targetClass)) {
                return true;
            }
        }
        return false;
    }
}

// Optional: Integration test to ensure the application context loads correctly
@SpringBootTest(classes = DocusenseApplication.class)
class DocusenseApplicationIntegrationTest {

    @Test
    void contextLoads() {
        // This test ensures that the Spring context loads successfully
        // with all the configured annotations and exclusions
        assertTrue(true, "Application context should load without errors");
    }
}