package com.doc.docusense.OAuth2;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String targetUrl = UriComponentsBuilder.fromUriString("/logini")
            .queryParam("error", "oauth2_error")
            .queryParam("message", exception.getLocalizedMessage())
            .build().toUriString();
        System.out.println("DEBUG: OAuth2 login failed: " + exception.getLocalizedMessage());

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
