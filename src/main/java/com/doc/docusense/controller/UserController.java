package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import static com.doc.docusense.controller.HtmlController.extractToken;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    private final JwtTokenUtil jwtUtil;

    @Autowired
    public UserController(UserService userService, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, JwtTokenUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Handles user registration requests.
     *
     * This method accepts a UserRegistrationDTO object from the request body,
     * performs validation checks (password matching and email presence),
     * checks for existing users, generates or updates verification tokens,
     * and registers new users if they do not already exist.
     *
     * @param dto UserRegistrationDTO object containing registration information
     * @return ResponseEntity with status and message indicating the registration result
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationDTO dto) {
        System.out.println("adadawdawd");
        try {
            // Extract email from request body
            logger.info("Received registration request for email: {}", dto.getEmail());

            // Check if password matches
            if (!dto.getPassword().equals(dto.getConfirmPassword())) {
                logger.warn("Password mismatch for email: {}", dto.getEmail());
                return ResponseEntity.badRequest().body("Passwords do not match");
            }

            // Check if provided email is valid
            if (dto.getEmail() == null || dto.getEmail().isEmpty()) {
                logger.warn("Empty email received");
                return ResponseEntity.badRequest().body("Email is required");
            }

            // Check if user already exists
            Optional<User> existingUser = userService.getUserByEmail(dto.getEmail());
            if (existingUser.isPresent()) {
                User user = existingUser.get();
                if (user.isVerified()) {
                    logger.warn("Attempt to register existing verified user: {}", dto.getEmail());
                    System.out.println("bbbbbbb");
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("User already registered and verified");
                }

                // Update verification token for unverified user
                String token = JwtTokenUtil.generateToken(dto.getEmail());
                user.setVerificationToken(token);
                System.out.println(user.toString());
                userService.saveUser(user);
                System.out.println(user.toString());
                System.out.println("MMMMMMMMM");
                logger.info("Updated verification token for existing user: {}", dto.getEmail());
                return ResponseEntity.ok("Verification email resent");
            }


            // Register new user
            User newUser = userService.registerNewUser(dto);
            logger.info("Successfully registered new user with ID: {}", newUser.getId());

            // Verify registration
            Optional<User> savedUserCheck = userService.getUserByEmail(dto.getEmail());
            if (!savedUserCheck.isPresent()) {
                logger.error("User not found after registration: {}", dto.getEmail());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Registration failed: User not saved");
            }
            System.out.println("ccccccccd");

            return ResponseEntity.ok()
                .body(Map.of(
                    "message", "User registered successfully. Please verify your email.",
                    "userId", newUser.getId(),
                    "email", newUser.getEmail()
                ));

        } catch (Exception e) {
            logger.error("Registration failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Registration failed: " + e.getMessage());
        }

    }

    /**
     * Handles user login requests.
     *
     * This method authenticates the user by checking their provided email and password.
     * If authentication is successful, it generates a JWT token, sets it in an HTTP-only cookie,
     * and returns user details along with the token. Otherwise, it responds with unauthorized status.
     *
     * @param email user's email provided as a request parameter
     * @param password user's password provided as a request parameter
     * @param response HttpServletResponse used to set the JWT token cookie
     * @return ResponseEntity with status and message indicating the login result
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password,
                                   HttpServletResponse response) {
        try {
            User user = userService.authenticate(email, password);

            if (user != null) {
                // Check if user is verified

                // Generate JWT token
                String token = JwtTokenUtil.generateToken(email);

                // Set token in HTTP-only cookie (so it cannot be accessed via JavaScript in the browser)
                Cookie jwtCookie = new Cookie("jwt_token", token);
                jwtCookie.setHttpOnly(true);
                jwtCookie.setPath("/");
                jwtCookie.setMaxAge(60); // 24 hours OR 1 hour = 60 sec?
                // jwtCookie.setSecure(true); // Uncomment for HTTPS
                response.addCookie(jwtCookie);

                logger.info("User {} logged in successfully", email);

                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Login successful",
                        "token", token,
                        "user", Map.of(
                                "email", user.getEmail(),
                                "id", user.getId()
                        )
                ));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid credentials"));
            }
        } catch (Exception e) {
            logger.error("Login failed for email: {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Login failed: " + e.getMessage()));
        }
    }

    /**
     * Checks the authentication status of the current user based on a JWT token.
     *
     * Extracts the JWT token from the request headers (e.g., Authorization header).
     * Validates the token to ensure it is properly signed and not expired.
     * Looks up the user by the email extracted from the token.
     * Confirms the user's verification status.
     *
     * Exceptions are caught and logged to ensure the method fails 'gracefully'.
     *
     * @param request the HTTP servlet request containing headers and other metadata
     * @return a ResponseEntity containing the authentication status JSON
     */
    @GetMapping("/auth-status")
    public ResponseEntity<?> checkAuthStatus(HttpServletRequest request) {
        try {
            // Extract the JWT token from the request header
            String token = HtmlController.extractToken(request);

            // No token provided => user not authenticated
            if (token == null) {
                return ResponseEntity.ok(Map.of("authenticated", false));
            }

            // Validate the JWT token
            if (jwtUtil.validateToken(token)) {
                // Extract email from token and look up the user in the database
                String email = jwtUtil.extractEmail(token);
                Optional<User> userOpt = userService.getUserByEmail(email);

                // User found and verified => return "authenticated = true" + user_info
                if (userOpt.isPresent() && userOpt.get().isVerified()) {
                    User user = userOpt.get();
                    return ResponseEntity.ok(Map.of(
                            "authenticated", true,
                            "email", user.getEmail(),
                            "userId", user.getId()
                    ));
                }
            }

            // Invalid token / user not verified
            return ResponseEntity.ok(Map.of("authenticated", false));

        } catch (Exception e) {
            // Unexpected errors
            logger.error("Auth status check failed", e);
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
    }


    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }


    /**
     * Retrieves a user by their email.
     * @param email of the user to retrieve
     * @return ResponseEntity containing the User object if found, or 404 Not Found if not.
     */
    @GetMapping("/{email:.+}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        // Regex (:.+) tells Spring to match everything after /users/, including dots and special characters
        return userService.getUserByEmail(email)
            .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
            .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }


    /**
     * Retrieves a list of users belonging to a specified department.
     * @param dept requested parameter - the department where to search for users
     * @return ResponseEntity containing a list of users or error messages(404, 400)
     */
    @GetMapping("/department")
    public ResponseEntity<?> getUsersByDepartment(@RequestParam Dept dept) {
        try {
            List<User> users = userService.getUsersByDept(dept);

            // No users found in the department
            if (users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No users found for department: " + dept);
            }
            return ResponseEntity.ok(users);
        } catch (IllegalArgumentException e) {
            // The provided dept is not a valid enum value = department doesn't exist
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid department value provided: " + dept);
        }
    }

    /**
     * Retrieves a list of users belonging to a specified office.
     * @param location requested parameter - the office where to search for users
     * @return ResponseEntity containing a list of users or error messages(404)
     */
    @GetMapping("/office")
    public ResponseEntity<?> getUsersByOffice(@RequestParam String location) {
        List<User> users = userService.getUsersByOffice(location);

        // No users found in the office
        if (users.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No users found for office location: " + location);
        }
        return ResponseEntity.ok(users);
    }

    /**
     * Retrieves a list of users with a specified role.
     * @param role requested parameter - the role to search users by
     * @return ResponseEntity containing a list of users or error messages(404)
     */
    @GetMapping("/role")
    public ResponseEntity<?> getUsersByCompanyRole(@RequestParam String role) {
        List<User> users = userService.getUsersByCompanyRole(role);

        // No users found with the provided role
        if (users.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No users found for company role: " + role);
        }
        return ResponseEntity.ok(users);
    }

    /**
     * Update user details of an existing user, identified by their email.
     * @param email of the user to be updates
     * @param updatedUser updated information provided in the request body
     * @return ResponseEntity with the updated user or an error message (404).
     */
    @PutMapping("/{email}")
    public ResponseEntity<User> updateUser(@PathVariable String email, @RequestBody User updatedUser) {
        Optional<User> userOpt = userService.getUserByEmail(email);
        // User not found
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

        // Update user's details
        User existing = userOpt.get();
        existing.setFirstName(updatedUser.getFirstName());
        existing.setSurname(updatedUser.getSurname());
        existing.setPhoneNumber(updatedUser.getPhoneNumber());
        existing.setOfficeLocation(updatedUser.getOfficeLocation());
        existing.setDept(updatedUser.getDept());
        existing.setCompanyRole(updatedUser.getCompanyRole());
        userService.saveUser(existing);

        return ResponseEntity.ok(existing);
    }

    /**
     * Deletes a user identified by their ID, only if the requester is an admin.
     * Call should look like this: /api/users/3?requesterEmail=admin@gmail.com
     *
     * @param requesterEmail email of admin who wants to perform the delete action
     * @param id of the user to be deleted
     * @return ResponseEntity with the status of the operation (200, 403, 404)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@RequestParam String requesterEmail, @PathVariable Long id) {
        Optional<User> requesterOpt = userService.getUserByEmail(requesterEmail);

        // If no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete users!");
        }

        // If user to be deleted does NOT exist
        if (!userService.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        userService.deleteById(id);
        return ResponseEntity.ok("User deleted successfully.");
    }

    /**
     * Promotes a user to admin role, only if the requester is an admin.
     * Call should look like this: /api/users/3/promote?requesterEmail=admin@gmail.com
     *
     * @param requesterEmail email of the admin who wants to promote a user
     * @param id of the user to be promoted
     * @return ResponseEntity with the status of the operation (200, 403, 404)
     */
    @PutMapping("/promote/{id}")
    public ResponseEntity<String> promoteToAdmin(@RequestParam String requesterEmail, @PathVariable Long id) {
        Optional<User> requesterOpt = userService.getUserByEmail(requesterEmail);

        // If no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can create admins!");
        }

        // Check if user exists
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        // Update user
        User user = userOpt.get();
        user.setAdmin(true);
        userService.saveUser(user);
        return ResponseEntity.ok("User promoted to admin.");
    }



    /**
     * Endpoint to verify a user's email using a JWT token.
     * If the token is valid and matches the user's verification token,
     * the user's account is marked as verified.
     *
     * @param token the verification JWT token
     * @return ResponseEntity with a verification result message
     */
    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        // Extract email from token
        String email = jwtUtil.extractEmail(token);

        // Find user by email
        Optional<User> userOpt = userService.getUserByEmail(email);

        // Check if user exists & token is valid
        if (userOpt.isEmpty() || userOpt.get().getVerificationToken() == null) {
            System.out.println("user not exists || invalid token");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
        }

        User user = userOpt.get();

        // Validate token and match it with stored token
        if (!jwtUtil.validateToken(token) || !token.equals(user.getVerificationToken())) {
            System.out.println("not validated token || token not match with stored");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
        }

        // Mark user as verified
        user.setVerificationToken(null);
        user.setVerified(true);
        userService.saveUser(user);

        System.out.println("email verified yey");
        return ResponseEntity.status(HttpStatus.CREATED).body("Email successfully verified!");
    }
}