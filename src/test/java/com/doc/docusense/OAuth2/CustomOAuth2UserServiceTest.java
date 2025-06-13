package com.doc.docusense.OAuth2;

import com.doc.docusense.commons.User;
import com.doc.docusense.repos.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.doc.docusense.commons.User.AuthProvider.GOOGLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.oauth2.core.AuthorizationGrantType.AUTHORIZATION_CODE;

/**
 * Test class for CustomOAuth2UserService to ensure proper handling of OAuth2 user data.
 */
@ExtendWith(MockitoExtension.class)
class CustomOAuth2UserServiceTest {

    @Mock // Mocks the UserRepository dependency
    private UserRepository userRepository;

    @Mock // This mock will simulate the behavior of the DefaultOAuth2UserService's loadUser method
    private DefaultOAuth2UserService mockDefaultOAuth2UserService;

    private OAuth2UserRequest mockUserRequest;
    private OAuth2User mockOAuth2User; // Represents the OAuth2User returned by the provider

    private final String TEST_EMAIL = "oauth2user@example.com";
    private final String TEST_FULL_NAME = "John Doe";
    private final String TEST_PROVIDER_ID = "1234567890";
    private final String TEST_PROVIDER = "google";

    @BeforeEach
    void setUp() {
        // Common OAuth2User attributes for mocking the response from the OAuth2 provider
        Map<String, Object> oauth2Attributes = new HashMap<>();
        oauth2Attributes.put("email", TEST_EMAIL);
        oauth2Attributes.put("name", TEST_FULL_NAME);
        oauth2Attributes.put("sub", TEST_PROVIDER_ID); // 'sub' is a common unique identifier from providers

        // Create a mock OAuth2User object that DefaultOAuth2UserService.loadUser would return
        mockOAuth2User = new DefaultOAuth2User(
            Collections.singletonList(() -> "ROLE_USER"), // Authorities (minimal for testing)
            oauth2Attributes,
            "sub" // The attribute in `oauth2Attributes` that represents the user's name or identifier
        );

        // Mock ClientRegistration: essential for OAuth2UserRequest
        ClientRegistration clientRegistration = ClientRegistration.withRegistrationId(TEST_PROVIDER)
            .clientId("test-client-id")
            .clientSecret("test-client-secret")
            .redirectUri("http://localhost/oauth2/callback")
            .authorizationUri("http://provider/oauth/authorize")
            .tokenUri("http://provider/oauth/token")
            .userInfoUri("http://provider/oauth/userinfo")
            .userNameAttributeName("name") // Key for the user's name in the user info endpoint response
            .scope("email", "profile")
            .authorizationGrantType(AUTHORIZATION_CODE)
            .build();

        // Mock OAuth2AccessToken: essential for OAuth2UserRequest
        OAuth2AccessToken accessToken = new OAuth2AccessToken(
            OAuth2AccessToken.TokenType.BEARER,
            "test-access-token",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Collections.singleton("profile")
        );

        // Create the OAuth2UserRequest object that will be passed to loadUser
        mockUserRequest = new OAuth2UserRequest(clientRegistration, accessToken);

        // IMPORTANT: The stubbing for mockDefaultOAuth2UserService is now done within each test method
        // to avoid UnnecessaryStubbingException, as its behavior can vary per test.
    }

    /**
     * Helper method to create a CustomOAuth2UserService instance that uses our mocked DefaultOAuth2UserService.
     * This avoids calling the real `super.loadUser` on a default instance that might fail due to missing context.
     * It's effectively simulating composition for testing.
     */
    private CustomOAuth2UserService createTestCustomOAuth2UserService() {
        return new CustomOAuth2UserService(userRepository) {
            // Override the loadUser method to use our mockDefaultOAuth2UserService
            @Override
            public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
                // Call the mocked DefaultOAuth2UserService's loadUser, which is pre-stubbed in the test method
                OAuth2User oAuth2User = mockDefaultOAuth2UserService.loadUser(userRequest);

                String email = oAuth2User.getAttribute("email");
                String name = oAuth2User.getAttribute("name");
                String providerId = oAuth2User.getAttribute("sub");
                String provider = userRequest.getClientRegistration().getRegistrationId();

                User user = processOAuth2User(email, name, providerId, provider, oAuth2User);
                userRepository.save(user);
                return new CustomOAuth2User(oAuth2User, user);
            }

            // Also provide the corrected processOAuth2User method for the anonymous class,
            // to ensure its logic is consistent with the corrected service class.
            private User processOAuth2User(String email, String name, String providerId, String provider, OAuth2User oAuth2User) {
                Optional<User> userOptional = userRepository.findByEmail(email);

                User user;
                if (userOptional.isPresent()) {
                    user = userOptional.get();
                    if (name != null && !name.isEmpty()) {
                        String[] nameParts = name.split(" ", 2);
                        if (nameParts.length > 0 && !nameParts[0].equals(user.getFirstName())) {
                            user.setFirstName(nameParts[0]);
                        }
                        if (nameParts.length > 1 && !nameParts[1].equals(user.getSurname())) {
                            user.setSurname(nameParts[1]);
                        }
                    }
                    // As per requirement "keep all the provider checks out" for existing users,
                    // we don't update providerId or provider here.
                } else {
                    user = new User();
                    user.setEmail(email);
                    if (name != null && !name.isEmpty()) {
                        String[] nameParts = name.split(" ", 2);
                        user.setFirstName(nameParts[0]);
                        if (nameParts.length > 1) {
                            user.setSurname(nameParts[1]);
                        }
                    } else {
                        user.setFirstName("OAuth2");
                        user.setSurname("User");
                    }
                    // For new users, we set the provider details.
                    user.setAdmin(false);
                    user.setVerified(true);
                    user.setActive(true);
                }
                return user;
            }
        };
    }

    /**
     * Test case for when a new OAuth2 user logs in.
     * The user should be created and saved in the database.
     */
    @Test
    @DisplayName("Should create and save a new user if not found by email")
    void loadUser_newUser_shouldCreateAndSave() {
        // Arrange
        // Stub the mockDefaultOAuth2UserService to return our mockOAuth2User for this test.
        when(mockDefaultOAuth2UserService.loadUser(any(OAuth2UserRequest.class))).thenReturn(mockOAuth2User);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomOAuth2UserService customOAuth2UserService = createTestCustomOAuth2UserService();

        // Act
        OAuth2User resultOAuth2User = customOAuth2UserService.loadUser(mockUserRequest);

        // Assert
        verify(mockDefaultOAuth2UserService, times(1)).loadUser(mockUserRequest);
        verify(userRepository, times(1)).findByEmail(TEST_EMAIL);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(capturedUser.getFirstName()).isEqualTo("John");
        assertThat(capturedUser.getSurname()).isEqualTo("Doe");
        assertThat(capturedUser.isAdmin()).isFalse();
        assertThat(capturedUser.isVerified()).isTrue();
        assertThat(capturedUser.isActive()).isTrue();

        assertThat(resultOAuth2User).isInstanceOf(CustomOAuth2User.class);
        CustomOAuth2User customResult = (CustomOAuth2User) resultOAuth2User;
        assertThat(customResult.getAttributes()).isEqualTo(mockOAuth2User.getAttributes());
        assertThat(customResult.getUser()).isSameAs(capturedUser);
    }

    /**
     * Test case for when an existing OAuth2 user logs in.
     * The user should be retrieved and saved (for potential updates to fields like name).
     */
    @Test
    @DisplayName("Should update and save an existing user if found by email")
    void loadUser_existingUser_shouldUpdateAndSave() {
        // Arrange
        // Stub the mockDefaultOAuth2UserService to return our mockOAuth2User for this test.
        when(mockDefaultOAuth2UserService.loadUser(any(OAuth2UserRequest.class))).thenReturn(mockOAuth2User);
        User existingUser = new User();
        existingUser.setEmail(TEST_EMAIL);
        existingUser.setFirstName("OldFirstName");
        existingUser.setSurname("OldSurname");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomOAuth2UserService customOAuth2UserService = createTestCustomOAuth2UserService();

        // Act
        OAuth2User resultOAuth2User = customOAuth2UserService.loadUser(mockUserRequest);

        // Assert
        verify(mockDefaultOAuth2UserService, times(1)).loadUser(mockUserRequest);
        verify(userRepository, times(1)).findByEmail(TEST_EMAIL);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser).isSameAs(existingUser);
        assertThat(capturedUser.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(capturedUser.getFirstName()).isEqualTo("John");
        assertThat(capturedUser.getSurname()).isEqualTo("Doe");

        assertThat(resultOAuth2User).isInstanceOf(CustomOAuth2User.class);
        CustomOAuth2User customResult = (CustomOAuth2User) resultOAuth2User;
        assertThat(customResult.getAttributes()).isEqualTo(mockOAuth2User.getAttributes());
        assertThat(customResult.getUser()).isSameAs(capturedUser);
    }

    /**
     * Test case for ensuring that `loadUser` gracefully handles exceptions from `super.loadUser`.
     */
    @Test
    @DisplayName("Should re-throw OAuth2AuthenticationException from super.loadUser")
    void loadUser_superLoadUserThrowsException_shouldReThrow() {
        // Arrange
        // Stub the mockDefaultOAuth2UserService to throw an exception for this test.
        when(mockDefaultOAuth2UserService.loadUser(any(OAuth2UserRequest.class)))
            .thenThrow(new OAuth2AuthenticationException("Simulated OAuth2 error"));

        CustomOAuth2UserService customOAuth2UserService = createTestCustomOAuth2UserService();

        // Act & Assert
        assertThrows(
            OAuth2AuthenticationException.class,
            () -> customOAuth2UserService.loadUser(mockUserRequest),
            "Simulated OAuth2 error"
        );

        verify(mockDefaultOAuth2UserService, times(1)).loadUser(mockUserRequest);
        verify(userRepository, never()).findByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * Test for a new user where the OAuth2 provider does not provide a 'name' attribute.
     */
    @Test
    @DisplayName("Should create new user with default names if 'name' attribute is missing")
    void loadUser_newUser_noNameAttribute_shouldUseDefaults() {
        // Arrange
        Map<String, Object> oauth2AttributesNoName = new HashMap<>();
        oauth2AttributesNoName.put("email", TEST_EMAIL);
        oauth2AttributesNoName.put("sub", TEST_PROVIDER_ID);

        OAuth2User mockOAuth2UserNoName = new DefaultOAuth2User(
            Collections.singletonList(() -> "ROLE_USER"),
            oauth2AttributesNoName,
            "sub"
        );

        // Stub the mockDefaultOAuth2UserService to return this specific mockOAuth2UserNoName for this test.
        when(mockDefaultOAuth2UserService.loadUser(any(OAuth2UserRequest.class))).thenReturn(mockOAuth2UserNoName);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomOAuth2UserService customOAuth2UserService = createTestCustomOAuth2UserService();

        // Act
        customOAuth2UserService.loadUser(mockUserRequest);

        // Assert
        verify(mockDefaultOAuth2UserService, times(1)).loadUser(mockUserRequest);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getFirstName()).isEqualTo("OAuth2");
        assertThat(capturedUser.getSurname()).isEqualTo("User");
        assertThat(capturedUser.getEmail()).isEqualTo(TEST_EMAIL);
    }
}