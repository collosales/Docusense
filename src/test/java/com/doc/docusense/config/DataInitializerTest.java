package com.doc.docusense.config;

import com.doc.docusense.SecurityConfig;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Test class for DataInitializer to ensure proper initialization of the admin user.
 */
@ExtendWith(MockitoExtension.class) // Enables Mockito annotations for JUnit 5
class DataInitializerTest {

    @InjectMocks // Injects mocks into the DataInitializer instance
    private DataInitializer dataInitializer;

    @Mock // Creates a mock UserService object
    private UserService userService;

    @Mock // Mock for ApplicationArguments (though not used in run() in this class)
    private ApplicationArguments applicationArguments;

    private final String ADMIN_EMAIL = "admin@docusense.com";


    @BeforeEach
    void setUp() {
        // Clear any previous Mockito interactions or stubbings
        reset(userService);
    }

    /**
     * Test case to verify that an admin user is created when one does not exist.
     *
     * @throws Exception if an error occurs during the run method
     */
    @Test
    @DisplayName("Should create admin user if it does not exist")
    void run_createsAdminUserWhenNotExists() throws Exception {
        // Given: userService.findByEmail returns empty (user does not exist)
        when(userService.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.empty());

        // When: the run method is executed
        dataInitializer.run(applicationArguments);

        // Then:
        // Verify that findByEmail was called once with the admin email
        verify(userService, times(1)).findByEmail(ADMIN_EMAIL);

        // Verify that saveUser was called once
        verify(userService, times(1)).update(any(User.class));

        // Optionally, capture the User object passed to saveUser and assert its properties
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).update(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getEmail()).isEqualTo(ADMIN_EMAIL);
        assertThat(savedUser.getFirstName()).isEqualTo("System");
        assertThat(savedUser.getSurname()).isEqualTo("Administrator");
        assertThat(savedUser.getCompanyRole()).isEqualTo("System Administrator");
        assertThat(savedUser.getHashPassword()).isNotBlank();
        assertThat(savedUser.getHashPassword()).startsWith("$2a$");
        assertThat(savedUser.isAdmin()).isTrue();
        assertThat(savedUser.isVerified()).isTrue();
        assertThat(savedUser.isActive()).isTrue();
        // You might want to assert other default properties as well
    }

    /**
     * Test case to verify that admin user creation is skipped when one already exists.
     *
     * @throws Exception if an error occurs during the run method
     */
    @Test
    @DisplayName("Should skip admin user creation if it already exists")
    void run_skipsAdminUserWhenExists() throws Exception {
        // Given: userService.findByEmail returns an Optional containing a User (user already exists)
        User existingAdmin = new User();
        existingAdmin.setEmail(ADMIN_EMAIL);
        when(userService.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(existingAdmin));

        // When: the run method is executed
        dataInitializer.run(applicationArguments);

        // Then:
        // Verify that findByEmail was called once
        verify(userService, times(1)).findByEmail(ADMIN_EMAIL);

        // Verify that saveUser was NEVER called
        verify(userService, never()).update(any(User.class));
    }

    /**
     * Test case to verify error handling during admin user initialization.
     *
     * @throws Exception if an error occurs during the run method (to satisfy method signature)
     */
    @Test
    @DisplayName("Should handle exceptions gracefully during admin user initialization")
    void run_handlesExceptionDuringInitialization() throws Exception {
        // Given: userService.findByEmail throws an exception (simulating a database error, etc.)
        RuntimeException testException = new RuntimeException("Database connection failed");
        when(userService.findByEmail(ADMIN_EMAIL)).thenThrow(testException);

        // When: the run method is executed
        // We don't expect an exception to propagate because of the try-catch in DataInitializer
        dataInitializer.run(applicationArguments);

        // Then:
        // Verify that findByEmail was called
        verify(userService, times(1)).findByEmail(ADMIN_EMAIL);

        // Verify that saveUser was NEVER called (as the error occurred before that)
        verify(userService, never()).update(any(User.class));
    }
}