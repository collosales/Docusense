package com.doc.docusense.OAuth2;

import static com.doc.docusense.commons.Dept.LEGAL;

import com.doc.docusense.commons.User;
import com.doc.docusense.controller.UserController;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Getter
@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;

    public OAuth2AuthenticationSuccessHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String token = JwtTokenUtil.extractToken(request);
        CustomOAuth2UserService service = new CustomOAuth2UserService(userRepository);
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        System.out.println("DEBUG: Token: " + token);
        String email = oAuth2User.getAttribute("email");
        String firstName = oAuth2User.getAttribute("given_name");
        String lastName = oAuth2User.getAttribute("family_name");

        userRepository.findByEmail(email)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setFirstName(firstName);
                newUser.setSurname(lastName);
                newUser.setDept(LEGAL);
                newUser.setHashPassword("<PASSWORD>");
                newUser.setVerified(true);
                newUser.setAuthProvider(User.AuthProvider.GOOGLE);
                return userRepository.save(newUser);
            });

        // Generate JWT token for the OAuth2 user
        token = JwtTokenUtil.generateToken(oAuth2User.getAttribute("email"));
        UserController.globalToken = token;
        Cookie jwtCookie = new Cookie("jwt_token", token);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        response.addCookie(jwtCookie);

        // Redirect to dashboard
        getRedirectStrategy().sendRedirect(request, response, "/dashboard");
    }

}