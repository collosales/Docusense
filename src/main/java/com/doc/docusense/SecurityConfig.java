package com.doc.docusense;

import com.doc.docusense.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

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
            // Disable CSRF for APIs and H2 console
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**", "/h2-console/**")
            )

            // Allow frame access for H2 console
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )

            // Configure endpoint access rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints and static resources
                .requestMatchers(
                    "/", "/login", "/logini", "/registeri",
                    "/api/users/register", "/api/users/verify",
                    "/api/users/auth-status", "/api/users/login",
                    "/css/**", "/signup.js", "/images/**",
                    "/webjars/**", "/h2-console/**",
                    "/upload", "/api/documents/upload", "/api/users/create", "api/users/tst", "/api/sign/**", "/documents",
                    "/api/documents/workflow/**", "/api/sign/workflow/{docuId}/test/{userId}", "/api/documents/mine",
                    "/sign", "/api/users/deactivate", "/api/users/check-email", "/api/users/delete", "/api/users/demote",
                    "/api/users/promote", "/api/notifications/create", "/api/notifications/**", "/api/notifications/user/**",
                    "/api/users/promote", "/api/documents/{docuId}/customWdocuId", "api/sign/{docuId}/signcustomWdocuId", "api/sign/this"
                ).permitAll()

                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            // Form login configuration
            .formLogin(form -> form
                .loginPage("/logini")
                .defaultSuccessUrl("/upload", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/api/users/logout"))
                .logoutSuccessUrl("/logini")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            );
        return http.build();
    }
}
