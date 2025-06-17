package com.doc.docusense.OAuth2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.doc.docusense.commons.User;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

@ExtendWith(MockitoExtension.class)
class CustomOAuth2UserTest {

    @Mock
    private OAuth2User mockOAuth2User; // Mock the OAuth2User dependency

    private User testUser;
    private CustomOAuth2User customOAuth2User;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setFirstName("John");
        testUser.setSurname("Doe");
        // Ensure other User properties are set if they are relevant elsewhere,
        // though not directly used by CustomOAuth2User's methods.

        // Initialize CustomOAuth2User with the mock and test user
        customOAuth2User = new CustomOAuth2User(mockOAuth2User, testUser);
    }

    @Test
    @DisplayName("Should return attributes from the wrapped OAuth2User")
    void getAttributes_shouldReturnOAuth2UserAttributes() {
        // Given
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("id", 123);
        attributes.put("name", "Test User");
        when(mockOAuth2User.getAttributes()).thenReturn(attributes);

        // When
        Map<String, Object> resultAttributes = customOAuth2User.getAttributes();

        // Then
        assertThat(resultAttributes).isEqualTo(attributes);
        assertThat(resultAttributes).containsEntry("id", 123);
        assertThat(resultAttributes).containsEntry("name", "Test User");
    }

    @Test
    @DisplayName("Should return a single ROLE_USER authority")
    void getAuthorities_shouldReturnRoleUser() {
        // When
        Collection<? extends GrantedAuthority> authorities = customOAuth2User.getAuthorities();

        // Then
        assertThat(authorities).isNotNull().hasSize(1);
        GrantedAuthority authority = authorities.iterator().next();
        assertThat(authority.getAuthority()).isEqualTo("ROLE_USER");
        assertThat(authority).isInstanceOf(SimpleGrantedAuthority.class);
    }

    @Test
    @DisplayName("Should return the user's email as the name")
    void getName_shouldReturnUserEmail() {
        // When
        String name = customOAuth2User.getName();

        // Then
        assertThat(name).isEqualTo(testUser.getEmail());
        assertThat(name).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should return the internal User object")
    void getUser_shouldReturnInternalUserObject() {
        // When
        User returnedUser = customOAuth2User.getUser();

        // Then
        assertThat(returnedUser).isSameAs(testUser); // Verify it's the exact same object
        assertThat(returnedUser.getEmail()).isEqualTo("test@example.com");
    }
}