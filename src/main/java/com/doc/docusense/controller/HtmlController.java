package com.doc.docusense.controller;

import com.doc.docusense.service.NotificationService;
import org.springframework.ui.Model;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Optional;

@Controller
public class HtmlController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    private final UserService userService;
    private final NotificationService notificationService;

    @Autowired
    public HtmlController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/")
    public String redirectToLogin(HttpServletRequest request) {
//        if (isUserLoggedIn(request)) {
//            return "redirect:/upload";
//        }
        return "redirect:/logini";
    }

    @GetMapping("/versions")
    public String versions(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }
        return "versions";
    }

    @GetMapping("/dashboard")
    public String home(HttpServletRequest request, Model model) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }

        String token = JwtTokenUtil.extractToken(request);
        String email = JwtTokenUtil.extractEmail(token);
        Optional<User> optUser = userService.findByEmail(email);

        if (optUser.isEmpty()) {
            return "redirect:/login";
        }

        User user = optUser.get();
        long unreadCount = notificationService.countUnread(user.getId());
        model.addAttribute("unreadCount", unreadCount);

        return "dashboard";
    }

    @GetMapping("/logini")
    public String loginPage(HttpServletRequest request) {
        if (isUserLoggedIn(request)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @GetMapping("/documents")
    public String viewDocs(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }
        return "documents";
    }

    @GetMapping("/notification")
    public String showNotificationPage(HttpServletRequest request, Model model) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }

        String token = JwtTokenUtil.extractToken(request);
        String email = JwtTokenUtil.extractEmail(token);
        Optional<User> opt_user = userService.findByEmail(email);

        if (!opt_user.isPresent()) {
            return "redirect:/login";
        }

        User user = opt_user.get();
        Long userId = user.getId();

        model.addAttribute("userId", userId);

        return "notification";
    }


    @GetMapping("/registeri")
    public String signupPage(HttpServletRequest request) {
        return "signup";
    }

    @GetMapping("/sign")
    public String sign(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/login";  // Redirect to login if not authenticated
        }
        return "sign";  // Return the documents view template
    }

    @GetMapping("/notification")
    public String notificationsPage(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/login";  // Redirect to login if not authenticated
        }
        return "notification"; // returns notification.html
    }

    /**
     * API endpoint to check authentication status (useful for AJAX calls).
     * @param request HttpServletRequest containing the potential JWT token
     * @return AuthStatus object containing the authentication state and user's email (if authenticated)
     */
    @GetMapping("/api/auth/status")
    @ResponseBody
    public AuthStatus checkAuthStatus(HttpServletRequest request) {
        boolean isAuthenticated = isUserLoggedIn(request);
        String userEmail = null;

        if (isAuthenticated) {
            String token = JwtTokenUtil.extractToken(request);
            if (token != null) {
                try {
                    userEmail = JwtTokenUtil.extractEmail(token);
                } catch (Exception e) {
                    // Token is invalid, user is not authenticated
                    isAuthenticated = false;
                }
            }
        }

        return new AuthStatus(isAuthenticated, userEmail);
    }

    /**
     * Checks if the user is logged in.
     * @param request HttpServletRequest containing the JWT token
     * @return true if the user is authenticated (valid token), false otherwise
     */
    private boolean isUserLoggedIn(HttpServletRequest request) {
        try {
            String token = JwtTokenUtil.extractToken(request);
            if (token == null) {
                return false;
            }

            return JwtTokenUtil.validateToken(token);

        } catch (Exception e) {
            // Any JWT parsing exception means the token is invalid
            return false;
        }
    }

//    /**
//     * Extracts the JWT token from the HTTP request.
//     * Checks in order: Authorization header, cookies, and request parameter.
//     * @param request HttpServletRequest containing the JWT token
//     * @return the extracted JWT token if present, otherwise null
//     */
//    static String extractToken(HttpServletRequest request) {
//        // Try to get token from Authorization header first (Bearer token)
//        String authHeader = request.getHeader("Authorization");
//        if (authHeader != null && authHeader.startsWith("Bearer ")) {
//            return authHeader.substring(7);
//        }
//
//        // Try to get token from cookie
//        Cookie[] cookies = request.getCookies();
//        if (cookies != null) {
//            for (Cookie cookie : cookies) {
//                if ("jwt_token".equals(cookie.getName()) || "token".equals(cookie.getName())) {
//                    return cookie.getValue();
//                }
//            }
//        }
//
//        // Try to get token from request parameter (for specific use cases)
//        String tokenParam = request.getParameter("token");
//        if (tokenParam != null && !tokenParam.isEmpty()) {
//            return tokenParam;
//        }
//
//        return null;
//    }

//    /**
//     * Helper method to get the authenticated user's email.
//     * @param request HttpServletRequest containing the JWT token
//     * @return the authenticated user's email if token is valid, otherwise null
//     */
//    private String getAuthenticatedUserEmail(HttpServletRequest request) {
//        try {
//            String token = JwtTokenUtil.extractToken(request);
//            if (token != null && JwtTokenUtil.validateToken(token)) {
//                return JwtTokenUtil.extractEmail(token);
//            }
//        } catch (Exception e) {
//            // Token is invalid
//        }
//        return null;
//    }

    // Response class for API calls
    public static class AuthStatus {
        private boolean authenticated;
        private String email;

        public AuthStatus(boolean authenticated, String email) {
            this.authenticated = authenticated;
            this.email = email;
        }

        public boolean isAuthenticated() {
            return authenticated;
        }

        public String getEmail() {
            return email;
        }

        public void setAuthenticated(boolean authenticated) {
            this.authenticated = authenticated;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}