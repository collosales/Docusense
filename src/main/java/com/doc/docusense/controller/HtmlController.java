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

    private final UserService userService;
    private final NotificationService notificationService;

    @Autowired
    public HtmlController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    /**
     * Redirects to the login page
     * @param request HTTP request
     * @return redirect to the login page
     */
    @GetMapping("/")
    public String redirectToLogin(HttpServletRequest request) {
        return "redirect:/logini";
    }

    /**
     * Displays the version page.
     * @param request HTTP request
     * @return versions page or redirect to login page
     */
    @GetMapping("/versions")
    public String versions(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }
        return "versions";
    }

    /**
     * Displays the dashboard page with unread notifications count.
     * @param request HTTP request
     * @param model Model to pass data for viewing it
     * @return dashboard page or redirect to login page
     */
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

    /**
     * Displays the login page, or redirects to dashboard if the particular user is logged in.
     * @param request HTTP request
     * @return login page or a redirect to the dashboard page
     */
    @GetMapping("/logini")
    public String loginPage(HttpServletRequest request) {
        if (isUserLoggedIn(request)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    /**
     * Displays the documents view
     * @param request HTTP request
     * @return documents page or redirect to login page
     */
    @GetMapping("/documents")
    public String viewDocs(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/logini";
        }
        return "documents";
    }

    /**
     * Displays the notification page
     * @param request HTTP request
     * @param model Model to pass data for viewing it
     * @return notifications page or redirect to login page
     */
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

    /**
     * Displays the user signup page.
     * @param request HTTP request
     * @return signup page
     */
    @GetMapping("/registeri")
    public String signupPage(HttpServletRequest request) {
        return "signup";
    }

    /**
     * Displays the signing interface
     * @param request HTTP request
     * @return sign page or redirect to login page
     */
    @GetMapping("/sign")
    public String sign(HttpServletRequest request) {
        if (!isUserLoggedIn(request)) {
            return "redirect:/login";  // Redirect to login if not authenticated
        }
        return "sign";  // Return the documents view template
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