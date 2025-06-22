package com.doc.docusense.controller;

import com.doc.docusense.commons.User;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.doc.docusense.util.JwtTokenUtil.extractToken;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtTokenUtil jwtUtil;
    private final SignatureRepository signatureRepository;
    public static String globalToken = null;

    @Autowired
    public UserController(UserService userService,
                          PasswordEncoder passwordEncoder, JwtTokenUtil jwtUtil, SignatureRepository signatureRepository) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.signatureRepository = signatureRepository;
    }

    /**
     * Endpoint for admins to create a new user account.
     * @param userDto the dto containing user registration info
     * @param request the HTTP servlet request
     * @return a ResponseEntity with a success or failure message and status code
     */
    //@PreAuthorize(value = "hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> createUserByAdmin(@RequestBody UserRegistrationDTO userDto, HttpServletRequest request) {
        try {
            System.out.println("DEBUG: Starting createUserByAdmin");

            // 1. Get the authenticated user from the JWT token
            String token = globalToken;
            System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));

            if (token == null) {
                System.out.println("DEBUG: Token is null - checking request details");
                System.out.println("DEBUG: Request method: " + request.getMethod());
                System.out.println("DEBUG: Request URI: " + request.getRequestURI());
                System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required - no token found"));
            }

            request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

            if (!jwtUtil.validateToken(token)) {
                System.out.println("DEBUG: Token validation failed");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required - invalid token"));
            }

            String currentUserEmail = jwtUtil.extractEmail(token);
            System.out.println("DEBUG: Current user email: " + currentUserEmail);

            if (currentUserEmail == null || currentUserEmail.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid authentication token"));
            }

            // 2. Verify the authenticated user exists and is admin
            Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
            if (currentUserOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "User not found"));
            }

            User currentUser = currentUserOpt.get();
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Only admins can create users"));
            }

            // 3. Validate input data
            if (userDto == null) { //not testable as JAVA does not allow for null DTO.
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "User data is required"));
            }

            // 4. Validate required fields
            if (userDto.getEmail() == null || userDto.getEmail().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Email is required"));
            }

            if (userDto.getFirstName() == null || userDto.getFirstName().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "First name is required"));
            }

            if (userDto.getPassword() == null || userDto.getPassword().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Password is required"));
            }

            if (userDto.getDept() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Department is required"));
            }

            // 5. Validate email format
            String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
            if (!userDto.getEmail().matches(emailRegex)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Invalid email format"));
            }

            // 6. Validate password strength (server-side validation)
            if (!isPasswordStrong(userDto.getPassword())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Password does not meet security requirements"));
            }

            // 7. Check if user with given email already exists
            if (userService.findByEmail(userDto.getEmail()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("success", false, "message", "User with this email already exists"));
            }

            // 11. Save to database
            User newUser = userService.saveUser(userDto);

            // 12. Log the action (replace with proper logging in production)
            System.out.println("Admin " + currentUserEmail + " created user: " + newUser.getEmail());

            // 13. Return success response (don't include sensitive data)
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "User created successfully",
                "userId", newUser.getId(),
                "userEmail", newUser.getEmail(),
                "createdBy", currentUserEmail
            ));

        } catch (DataIntegrityViolationException e) {
            System.out.println("ERROR: Data integrity violation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("success", false, "message", "User creation failed due to data conflict"));
        } catch (Exception e) {
            System.out.println("ERROR: Exception in createUserByAdmin: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "User creation failed due to server error"));
        }
    }

    // Helper method for password validation (add this to your class)
    private boolean isPasswordStrong(String password) {
        // Server-side password validation matching frontend requirements
        if (password == null || password.length() < 12) {
            return false;
        }

        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        boolean noRepeated = !password.matches(".*(.)\\1{2,}.*"); // No 3+ repeated chars

        // Check against common passwords
        String[] commonPasswords = {"password", "123456", "12345678", "qwerty", "abc123",
            "password123", "admin123", "letmein", "welcome123",
            "password1", "123456789", "qwerty123"};
        boolean notCommon = !Arrays.stream(commonPasswords)
            .anyMatch(common -> common.equalsIgnoreCase(password));

        return hasUpper && hasLower && hasDigit && hasSpecial && noRepeated && notCommon;
    }


    /**
     * Endpoint for admins to delete a user by email.
     * @param email the email of the user to delete
     * @param request the HTTP servlet request
     * @return a ResponseEntity indicating success or failure with status code
     */
    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam("userId") String email, HttpServletRequest request) {
        String token = globalToken;

        System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));
        if (token == null) {
            System.out.println("DEBUG: Token is null - checking request details");
            System.out.println("DEBUG: Request method: " + request.getMethod());
            System.out.println("DEBUG: Request URI: " + request.getRequestURI());
            System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - no token found"));
        }

        request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

        if (!jwtUtil.validateToken(token)) {
            System.out.println("DEBUG: Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - invalid token"));
        }

        String currentUserEmail = jwtUtil.extractEmail(token);
        System.out.println("DEBUG: Current user email: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Invalid authentication token"));
        }

        // 2. Verify the authenticated user exists and is admin
        Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "User not found"));
        }

        User currentUser = currentUserOpt.get();
        if (!currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "Only admins can delete users"));
        }
        Optional<User> subject = userService.findByEmail(email);
        if (subject.isPresent()) {
            if (signatureRepository.findAllByPersonsEmail(email).isEmpty()) {
                userService.deleteByEmail(subject.get().getEmail());
                return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("success", true, "message", "User deleted."));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Documents are still linked to account."));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("success", false, "message", "User not in database."));
    }

    /**
     * Endpoint for admins to deactivate a user account by email.
     * @param email the email of the user to deactivate
     * @param request the HTTP servlet request
     * @return a ResponseEntity indicating success or failure with status code
     */
    @PutMapping("/deactivate")
    public ResponseEntity<?> deactivateUser(@RequestParam("userId") String email, HttpServletRequest request) {
        String token = globalToken;

        System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));
        if (token == null) {
            System.out.println("DEBUG: Token is null - checking request details");
            System.out.println("DEBUG: Request method: " + request.getMethod());
            System.out.println("DEBUG: Request URI: " + request.getRequestURI());
            System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - no token found"));
        }

        request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

        if (!jwtUtil.validateToken(token)) {
            System.out.println("DEBUG: Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - invalid token"));
        }

        String currentUserEmail = jwtUtil.extractEmail(token);
        System.out.println("DEBUG: Current user email: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Invalid authentication token"));
        }

        // 2. Verify the authenticated user exists and is admin
        Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "User not found"));
        }

        User currentUser = currentUserOpt.get();
        if (!currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "Only admins can deactivate accounts"));
        }
        Optional<User> subject = userService.findByEmail(email);
        if (subject.isPresent()) {
            if (!subject.get().isActive()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "User already deactivated"));
            } else {
                subject.get().setActive(false);
                userService.update(subject.get());
                return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("success", true, "message", "User deactivated"));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("success", false, "message", "User not in database."));

    }

    /**
     * Endpoint for admins to promote a user account by email.
     * @param email the email of the user to promote
     * @param request the HTTP servlet request
     * @return a ResponseEntity indicating success or failure with status code
     */
    @PutMapping("/promote")
    public ResponseEntity<?> promoteUser(@RequestParam("userId") String email, HttpServletRequest request) {
        String token = globalToken;

        System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));
        if (token == null) {
            System.out.println("DEBUG: Token is null - checking request details");
            System.out.println("DEBUG: Request method: " + request.getMethod());
            System.out.println("DEBUG: Request URI: " + request.getRequestURI());
            System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - no token found"));
        }

        request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

        if (!jwtUtil.validateToken(token)) {
            System.out.println("DEBUG: Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - invalid token"));
        }

        String currentUserEmail = jwtUtil.extractEmail(token);
        System.out.println("DEBUG: Current user email: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Invalid authentication token"));
        }
        // 2. Verify the authenticated user exists and is admin
        Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "User not found"));
        }

        User currentUser = currentUserOpt.get();
        if (!currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "Only admins can promote accounts"));
        }
        Optional<User> subject = userService.findByEmail(email);
        if (subject.isPresent()) {
            if (subject.get().isAdmin()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "User already admin."));
            } else {
                subject.get().setAdmin(true);
                userService.update(subject.get());
                return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("success", true, "message", "User promoted!"));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("success", false, "message", "User not in database."));

    }

    /**
     * Endpoint for admins to demote a user account by email.
     * @param email the email of the user to demote
     * @param request the HTTP servlet request
     * @return a ResponseEntity indicating success or failure with status code
     */
    @PutMapping("/demote")
    public ResponseEntity<?> demoteUser(@RequestParam("userId") String email, HttpServletRequest request) {
        String token = globalToken;

        System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));
        if (token == null) {
            System.out.println("DEBUG: Token is null - checking request details");
            System.out.println("DEBUG: Request method: " + request.getMethod());
            System.out.println("DEBUG: Request URI: " + request.getRequestURI());
            System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - no token found"));
        }

        request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

        if (!jwtUtil.validateToken(token)) {
            System.out.println("DEBUG: Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Authentication required - invalid token"));
        }

        String currentUserEmail = jwtUtil.extractEmail(token);
        System.out.println("DEBUG: Current user email: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Invalid authentication token"));
        }

        // 2. Verify the authenticated user exists and is admin
        Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "User not found"));
        }

        User currentUser = currentUserOpt.get();
        if (!currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("success", false, "message", "Only admins can demote accounts"));
        }
        Optional<User> subject = userService.findByEmail(email);
        if (subject.isPresent()) {
            if (!subject.get().isAdmin()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "User already not admin."));
            } else {
                subject.get().setAdmin(false);
                userService.update(subject.get());
                return ResponseEntity.status(HttpStatus.OK)
                    .body(Map.of("success", true, "message", "User demoted."));
            }
        }
        System.out.println("hello");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("success", false, "message", "User not in database."));

    }

    /**
     * Public endpoint for user self-registration
     * Users can register themselves but need email verification
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationDTO dto) {
        try {
            System.out.println("INFO: Received registration request for email: " + dto.getEmail());

            // Validate password confirmation
            if (!dto.getPassword().equals(dto.getConfirmPassword())) {
                System.out.println("WARN: Password mismatch for email: " + dto.getEmail());
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Passwords do not match"));
            }

            // Validate required fields
            if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
                System.out.println("WARN: Empty email received");
                return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Email is required"));
            }

            // Normalize email for consistency
            String normalizedEmail = dto.getEmail().toLowerCase().trim();

            // Check if user already exists
            Optional<User> existingUser = userService.findByEmail(normalizedEmail);
            if (existingUser.isPresent()) {
                User user = existingUser.get();
                if (user.isVerified()) {
                    System.out.println("WARN: Attempt to register existing verified user: " + normalizedEmail);
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("success", false, "message", "User already registered and verified"));
                }

                // Update existing unverified user instead of creating new one
                user = userService.updateFromDTO(dto);

                // Generate new verification token
                String token = jwtUtil.generateToken(normalizedEmail);
                user.setVerificationToken(token);

                // Save the updated user
                userService.update(user);
                System.out.println("INFO: Updated verification token for existing user: " + normalizedEmail);

                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Verification email resent",
                    "userId", user.getId(),
                    "email", user.getEmail()
                ));
            }

            // DO NOT SET ID - let it be auto-generated
            User newUser = userService.registerNewUser(dto);

            // Save new user - use saveUser method that handles transactions properly
            //userService.update(newUser);
            System.out.println("INFO: Successfully registered new user with ID: " + newUser.getId());

            // Verify user was saved properly
            if (newUser.getId() == null) {
                System.out.println("ERROR: User ID is null after save operation");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Registration failed: User not saved properly"));
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "User registered successfully. Please verify your email.",
                "userId", newUser.getId(),
                "email", newUser.getEmail()
            ));

        } catch (DataIntegrityViolationException e) {
            System.out.println("ERROR: Data integrity violation during registration: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("success", false, "message", "Registration failed: Email already exists"));
        } catch (Exception e) {
            System.out.println("ERROR: Registration failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Registration failed: " + e.getMessage()));
        }
    }


    /**
     * Handles user login by validating credentials and generating a JWT token.
     * @param email    the user's email address
     * @param password the user's password
     * @param response the HTTP response for the cookie
     * @param request  the HTTP request
     * @return ResponseEntity with login result and the user info or a specific error message
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password,
                                   HttpServletResponse response, HttpServletRequest request) {
        try {
            System.out.println("DEBUG: Login attempt for email: " + email);

            User user = userService.authenticate(email, password);
            System.out.println("DEBUG: Authentication result: " + (user != null ? "SUCCESS" : "FAILED"));
            if (user != null) {
                // Use instance method instead of static method
                String token = jwtUtil.generateToken(email);
                globalToken = token;
                request.setAttribute("Authorization", "Bearer " + globalToken);
                System.out.println("DEBUG: Generated token: " + (token != null && !token.isEmpty() ? "YES" : "NO"));

                Cookie jwtCookie = new Cookie("jwt_token", token);
                jwtCookie.setHttpOnly(true);
                jwtCookie.setSecure(false); // Set to true in production with HTTPS
                jwtCookie.setPath("/");
                jwtCookie.setMaxAge(60 * 60 * 24); // 24 hours
                response.addCookie(jwtCookie);

                System.out.println("DEBUG: Cookie set with name: jwt_token, path: /, maxAge: " + (60 * 60 * 24));
                System.out.println("INFO: User " + email + " logged in successfully");
                if (user.isActive()) {
                    return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Login successful",
                        "token", token,
                        "user", Map.of(
                            "email", user.getEmail(),
                            "id", user.getId(),
                            "isAdmin", user.isAdmin()
                        )
                    ));
                } else {
                    System.out.println("WARN: Login failed - inactive user " + email);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Inactive user"));
                }
            } else {
                System.out.println("WARN: Login failed - invalid credentials for: " + email);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid credentials"));
            }
        } catch (Exception e) {
            System.out.println("ERROR: Login failed for email: " + email + " - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Login failed: " + e.getMessage()));
        }
    }

    /**
     * Handles user logout by invalidating the JWT token and clearing the auth cookie.
     * @param request  the HTTP request
     * @param response the HTTP response to clear cookie in this case
     * @return ResponseEntity indicating logout success
     * @throws SignatureException if the token signature is invalid
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) throws SignatureException {
        String token = JwtTokenUtil.extractToken(request);
        if (token != null) {
            JwtTokenUtil.invalidateToken(token);
        }

        // Invalidate cookie (must match name and path)
        ResponseCookie clearedCookie = ResponseCookie.from("jwt_token", "")
            .path("/")
            .maxAge(0)
            .httpOnly(false)
            .sameSite("Strict")
//                .secure(isProductionEnvironment()) // conditional secure flag
            .build();
        response.setHeader(HttpHeaders.SET_COOKIE, clearedCookie.toString());


        response.setHeader(HttpHeaders.SET_COOKIE, clearedCookie.toString());
        globalToken = null;
        return ResponseEntity.ok().body("Logged out");
    }

    /**
     * Checks the current authentication status of the user.
     * @param request the HTTP request
     * @return ResponseEntity with authentication status and the user info or an error message
     */
    @GetMapping("/auth-status")
    public ResponseEntity<?> checkAuthStatus(HttpServletRequest request) {
        try {
            // Use the same extractToken method consistently
            String token = extractToken(request);
            globalToken = token;
            if (token == null || !jwtUtil.validateToken(globalToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("authenticated", false, "message", "Token does not exist or could not be validated"));
            }


            String email = JwtTokenUtil.extractEmail(token);
            Optional<User> userOpt = userService.findByEmail(email);

            if (userOpt.isPresent() && userOpt.get().isVerified()) {
                User user = userOpt.get();
                return ResponseEntity.ok(Map.of(
                    "authenticated", true,
                    "email", user.getEmail(),
                    "userId", user.getId(),
                    "isAdmin", user.isAdmin()
                ));
            }

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("authenticated", false, "message", "user does not exist or is not verified"));

        } catch (Exception e) {
            System.out.println("ERROR: Auth status check failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("authenticated", false, "message", "ERROR: Auth status check failed: " + e.getMessage()));
        }
    }

    /**
     * Admin-only endpoint to get all users
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null || !JwtTokenUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required"));
            }

            String currentUserEmail = JwtTokenUtil.extractEmail(token);
            Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);

            if (currentUserOpt.isEmpty() || !currentUserOpt.get().isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Admin privileges required"));
            }

            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(Map.of("success", true, "users", users));

        } catch (Exception e) {
            System.out.println("ERROR: Get all users failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "Get all users failed: " + e.getMessage()));
        }
    }

    /**
     * Checks whether the provided email address is unique (i.e., not already registered).
     * @param request a map containing the email to check
     * @return a map with a single key "isUnique" indicating the uniqueness
     */
    @PostMapping("/check-email")
    public Map<String, Boolean> checkEmailUniqueness(@RequestBody Map<String, String> request) {
        System.out.println("cechiiii");
        String email = request.get("email");
        boolean isUnique = !userService.existsByEmail(email.toLowerCase().trim());

        Map<String, Boolean> response = new HashMap<>();
        response.put("isUnique", isUnique);
        return response;
    }

    /**
     * Retrieves the current global JWT token
     * @return ResponseEntity containing the token and status with respect to availability
     */
    @GetMapping("/global-token")
    public ResponseEntity<Map<String, String>> getGlobalToken() {
        Map<String, String> response = new HashMap<>();
        if (globalToken != null && !globalToken.isEmpty()) {
            response.put("token", globalToken);
            response.put("status", "available");
        } else {
            response.put("status", "not_available");
            response.put("message", "No global token available");
        }
        return ResponseEntity.ok(response);
    }


    /**
     * Method that escalates an user to be able to make workflows
     * Caller must be an admin
     * @param email email of user to escalate
     * @param request request containing info about caller
     * @return different statuses and returns
     */
    @PutMapping("/wfMaker")
    public ResponseEntity<?> changeUserFlowability(@RequestParam("userId") String email, HttpServletRequest request) {
        String token = JwtTokenUtil.extractEmail(JwtTokenUtil.extractToken(request));

        System.out.println("DEBUG: Extracted token: " + (token != null ? "YES" : "NULL"));
        if (token == null) {
            System.out.println("DEBUG: Token is null - checking request details");
            System.out.println("DEBUG: Request method: " + request.getMethod());
            System.out.println("DEBUG: Request URI: " + request.getRequestURI());
            System.out.println("DEBUG: Content-Type: " + request.getHeader("Content-Type"));

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required - no token found"));
        }

        request.setAttribute("Authorization", "Bearer " + token.substring(7, token.length() - 1));

        if (!jwtUtil.validateToken(token)) {
            System.out.println("DEBUG: Token validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authentication required - invalid token"));
        }

        String currentUserEmail = jwtUtil.extractEmail(token);
        System.out.println("DEBUG: Current user email: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid authentication token"));
        }
        // 2. Verify the authenticated user exists and is admin
        Optional<User> currentUserOpt = userService.findByEmail(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "User not found"));
        }

        User currentUser = currentUserOpt.get();
        if (!currentUser.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Only admins can promote accounts"));
        }
        Optional<User> subject = userService.findByEmail(email);
        System.out.println("found " + email);
        if (subject.isPresent()) {
            if (subject.get().isAdmin()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "User already admin."));
            } else {
                subject.get().setCanMW(!subject.get().isCanMW());
                userService.update(subject.get());
                return ResponseEntity.status(HttpStatus.OK)
                        .body(Map.of("success", true, "message", "User promoted!"));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", "User not in database."));

    }
}