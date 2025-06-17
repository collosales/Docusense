package com.doc.docusense.OAuth2;

import static com.doc.docusense.commons.Dept.LEGAL;
import static com.doc.docusense.commons.User.AuthProvider.GOOGLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.doc.docusense.commons.User;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.RedirectStrategy;

@ExtendWith(MockitoExtension.class)
class OAuth2AuthenticationSuccessHandlerTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final String TEST_EMAIL = "oauth2user@example.com";
    private final String TEST_GIVEN_NAME = "Jane";
    private final String TEST_FAMILY_NAME = "Doe";
    private final String TEST_JWT_TOKEN = "mock-jwt-token-from-generator";
    private final String EXTRACTED_TOKEN = "extracted-token-from-request";
    private OAuth2AuthenticationSuccessHandler handler;
    @Mock
    private UserRepository userRepository;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private Authentication authentication;
    @Mock
    private OAuth2User oAuth2User;
    @Mock
    private RedirectStrategy redirectStrategy;

    @BeforeEach
    void setUp() {
        handler = new OAuth2AuthenticationSuccessHandler(userRepository) {
            @Override
            protected RedirectStrategy getRedirectStrategy() {
                return redirectStrategy;
            }
        };

        when(authentication.getPrincipal()).thenReturn(oAuth2User);
        when(oAuth2User.getAttribute("email")).thenReturn(TEST_EMAIL);
        when(oAuth2User.getAttribute("given_name")).thenReturn(TEST_GIVEN_NAME);
        when(oAuth2User.getAttribute("family_name")).thenReturn(TEST_FAMILY_NAME);

        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Should generate token, add cookie, and redirect for an existing user")
    void onAuthenticationSuccess_existingUser_shouldGenerateTokenAndRedirect() throws IOException, ServletException {
        // Arrange
        User existingUser = new User();
        existingUser.setEmail(TEST_EMAIL);
        existingUser.setFirstName("OldFirstName");
        existingUser.setSurname("OldSurname");

        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(existingUser));

        try (MockedStatic<JwtTokenUtil> mockedStaticJwtTokenUtil = mockStatic(JwtTokenUtil.class)) {
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.extractToken(request)).thenReturn(EXTRACTED_TOKEN);
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.generateToken(TEST_EMAIL)).thenReturn(TEST_JWT_TOKEN);

            // Act
            handler.onAuthenticationSuccess(request, response, authentication);

            // Assert
            verify(userRepository, times(1)).findByEmail(TEST_EMAIL);
            verify(userRepository, never()).save(any(User.class)); // Verify save() was NOT called

            mockedStaticJwtTokenUtil.verify(() -> JwtTokenUtil.extractToken(request), times(1));
            mockedStaticJwtTokenUtil.verify(() -> JwtTokenUtil.generateToken(TEST_EMAIL), times(1));

            ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
            verify(response, times(1)).addCookie(cookieCaptor.capture());
            Cookie capturedCookie = cookieCaptor.getValue();
            assertThat(capturedCookie.getName()).isEqualTo("jwt_token");
            assertThat(capturedCookie.getValue()).isEqualTo(TEST_JWT_TOKEN);
            assertThat(capturedCookie.isHttpOnly()).isTrue();
            assertThat(capturedCookie.getPath()).isEqualTo("/");

            verify(redirectStrategy, times(1)).sendRedirect(eq(request), eq(response), eq("/dashboard"));

            assertThat(outContent.toString()).contains("DEBUG: Token: " + EXTRACTED_TOKEN);
        }
    }

    @Test
    @DisplayName("Should create, save user, generate token, add cookie, and redirect for a new user")
    void onAuthenticationSuccess_newUser_shouldCreateSaveUserGenerateTokenAndRedirect()
        throws IOException, ServletException {
        // Arrange
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertThat(savedUser.getEmail()).isEqualTo(TEST_EMAIL);
            assertThat(savedUser.getFirstName()).isEqualTo(TEST_GIVEN_NAME);
            assertThat(savedUser.getSurname()).isEqualTo(TEST_FAMILY_NAME);
            assertThat(savedUser.getDept()).isEqualTo(LEGAL);
            assertThat(savedUser.getHashPassword()).isEqualTo("<PASSWORD>");
            assertThat(savedUser.isVerified()).isTrue();
            assertThat(savedUser.getAuthProvider()).isEqualTo(GOOGLE);
            return savedUser;
        });

        try (MockedStatic<JwtTokenUtil> mockedStaticJwtTokenUtil = mockStatic(JwtTokenUtil.class)) {
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.extractToken(request)).thenReturn(EXTRACTED_TOKEN);
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.generateToken(TEST_EMAIL)).thenReturn(TEST_JWT_TOKEN);

            // Act
            handler.onAuthenticationSuccess(request, response, authentication);

            // Assert
            verify(userRepository, times(1)).findByEmail(TEST_EMAIL);
            verify(userRepository, times(1)).save(any(User.class));

            mockedStaticJwtTokenUtil.verify(() -> JwtTokenUtil.extractToken(request), times(1));
            mockedStaticJwtTokenUtil.verify(() -> JwtTokenUtil.generateToken(TEST_EMAIL), times(1));

            ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
            verify(response, times(1)).addCookie(cookieCaptor.capture());
            Cookie capturedCookie = cookieCaptor.getValue();
            assertThat(capturedCookie.getName()).isEqualTo("jwt_token");
            assertThat(capturedCookie.getValue()).isEqualTo(TEST_JWT_TOKEN);
            assertThat(capturedCookie.isHttpOnly()).isTrue();
            assertThat(capturedCookie.getPath()).isEqualTo("/");

            verify(redirectStrategy, times(1)).sendRedirect(eq(request), eq(response), eq("/dashboard"));

            assertThat(outContent.toString()).contains("DEBUG: Token: " + EXTRACTED_TOKEN);
        }
    }

    @Test
    @DisplayName("Should handle missing 'given_name' and 'family_name' attributes for new user gracefully")
    void onAuthenticationSuccess_newUser_noNameAttributes_shouldHandleGracefully() throws IOException, ServletException {
        // Arrange
        when(oAuth2User.getAttribute("given_name")).thenReturn(null);
        when(oAuth2User.getAttribute("family_name")).thenReturn(null);
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertThat(savedUser.getFirstName()).isNull();
            assertThat(savedUser.getSurname()).isNull();
            return savedUser;
        });

        try (MockedStatic<JwtTokenUtil> mockedStaticJwtTokenUtil = mockStatic(JwtTokenUtil.class)) {
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.extractToken(request)).thenReturn(EXTRACTED_TOKEN);
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.generateToken(TEST_EMAIL)).thenReturn(TEST_JWT_TOKEN);

            // Act
            handler.onAuthenticationSuccess(request, response, authentication);

            // Assert
            verify(userRepository, times(1)).save(any(User.class));
        }
    }

    @Test
    @DisplayName("Should handle empty 'given_name' and 'family_name' attributes for new user gracefully")
    void onAuthenticationSuccess_newUser_emptyNameAttributes_shouldHandleGracefully() throws IOException, ServletException {
        // Arrange
        when(oAuth2User.getAttribute("given_name")).thenReturn("");
        when(oAuth2User.getAttribute("family_name")).thenReturn("");
        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertThat(savedUser.getFirstName()).isEmpty();
            assertThat(savedUser.getSurname()).isEmpty();
            return savedUser;
        });

        try (MockedStatic<JwtTokenUtil> mockedStaticJwtTokenUtil = mockStatic(JwtTokenUtil.class)) {
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.extractToken(request)).thenReturn(EXTRACTED_TOKEN);
            mockedStaticJwtTokenUtil.when(() -> JwtTokenUtil.generateToken(TEST_EMAIL)).thenReturn(TEST_JWT_TOKEN);

            // Act
            handler.onAuthenticationSuccess(request, response, authentication);

            // Assert
            verify(userRepository, times(1)).save(any(User.class));
        }
    }
}