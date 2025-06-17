package com.doc.docusense;

import com.doc.docusense.OAuth2.CustomOAuth2UserService;
import com.doc.docusense.OAuth2.OAuth2AuthenticationFailureHandler;
import com.doc.docusense.OAuth2.OAuth2AuthenticationSuccessHandler;
import com.doc.docusense.security.JwtAuthenticationFilter;
import com.doc.docusense.security.RestAccessDeniedHandler;
import com.doc.docusense.security.RestAuthenticationEntryPoint;
import com.doc.docusense.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final UserService userService;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public UserService userDetailsService() {
        return userService;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Configure CSRF - disable for APIs, allow for web forms
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**", "/h2-console/**", "/oauth2/**")
            )

            // Allow frame access for H2 console
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )

            // Configure endpoint access rules
            .authorizeHttpRequests(auth -> auth
                // Public web pages and static resources
                .requestMatchers(
                    "/", "/login", "/logini", "/versions", "/registeri", "/dashboard",
                    "/css/**", "/signup.js", "/images/**",
                    "/webjars/**", "/h2-console/**", "/documents", "/sign",
                    "/actuator/prometheus", "/api/users/check-email",
                    "/upload", "/k6/**", "/api/notifications/", "/api/users/logout",
                    "/login.html", "/oauth2/**", "/login/oauth2/**", "/api/documents/**",
                    "/api/documents/{docuId}/versions/compare", "/api/documents/***"
                ).permitAll()

                // Public API endpoints (no authentication required)
                .requestMatchers(
                    "/api/users/register", "/api/users/verify",
                    "/api/users/login", "/api/users/auth-status",
                    "/api/sign/**", "/api/documents/**", "/api/users/**",
                    "/api/auth/oauth2/**"
                ).permitAll()

                // Web pages that require authentication
                .requestMatchers("/dashboard").authenticated()

                // All other requests require authentication
                .anyRequest().authenticated()
            )

            // Add JWT filter for API endpoints
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

            // Configure exception handling for REST APIs
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new RestAuthenticationEntryPoint())
                .accessDeniedHandler(new RestAccessDeniedHandler())
            )

            // OAuth2 login configuration
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/logini")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/logini?error=oauth2").successHandler(oAuth2AuthenticationSuccessHandler)
                .failureHandler(oAuth2AuthenticationFailureHandler)
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(customOAuth2UserService) // You'll need to create this
                )
            )


            // Form login configuration for web pages
            .formLogin(form -> form
                .loginPage("/logini")
                .loginProcessingUrl("/perform_login")
                .defaultSuccessUrl("/dashboard", true)
                //.failureUrl("/logini?error=true")
                .permitAll()
            )

            // Session management - hybrid approach
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                // This allows sessions for web pages but JWT filter handles API auth
            )

            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/api/users/logout"))
                .logoutSuccessUrl("/logini")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID", "jwt_token")
            );

        return http.build();
    }
}