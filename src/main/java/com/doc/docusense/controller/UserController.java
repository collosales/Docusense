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

    private final UserRepository userRepository;

    private final JwtTokenUtil jwtUtil;

    @Autowired
    public UserController(UserService userService, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, JwtTokenUtil jwtUtil) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationDTO dto) {
        System.out.println("adadawdawd");
        try {
            logger.info("Received registration request for email: {}", dto.getEmail());

            // Validation
            if (!dto.getPassword().equals(dto.getConfirmPassword())) {
                logger.warn("Password mismatch for email: {}", dto.getEmail());
                return ResponseEntity.badRequest().body("Passwords do not match");
            }
            if (dto.getEmail() == null || dto.getEmail().isEmpty()) {
                logger.warn("Empty email received");
                return ResponseEntity.badRequest().body("Email is required");
            }

            // Check for existing user
            Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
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
                userRepository.save(user);
                System.out.println(user.toString());
                System.out.println("MMMMMMMMM");
                logger.info("Updated verification token for existing user: {}", dto.getEmail());
                return ResponseEntity.ok("Verification email resent");
            }


            // Register new user
            User newUser = userService.registerNewUser(dto);
            logger.info("Successfully registered new user with ID: {}", newUser.getId());

            // Verify registration
            Optional<User> savedUserCheck = userRepository.findByEmail(dto.getEmail());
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

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password,
                                   HttpServletResponse response) {
        try {
            User user = userService.authenticate(email, password);

            if (user != null) {
                // Check if user is verified

                // Generate JWT token
                String token = JwtTokenUtil.generateToken(email);

                // Set token in HTTP-only cookie
                Cookie jwtCookie = new Cookie("jwt_token", token);
                jwtCookie.setHttpOnly(true);
                jwtCookie.setPath("/");
                jwtCookie.setMaxAge(60); // 24 hours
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

    // NEW METHOD - Auth status check endpoint
    @GetMapping("/auth-status")
    public ResponseEntity<?> checkAuthStatus(HttpServletRequest request) {
        try {
            String token = HtmlController.extractToken(request);

            if (token == null) {
                return ResponseEntity.ok(Map.of("authenticated", false));
            }

            if (jwtUtil.validateToken(token)) {
                String email = jwtUtil.extractEmail(token);
                Optional<User> userOpt = userRepository.findByEmail(email);

                if (userOpt.isPresent() && userOpt.get().isVerified()) {
                    User user = userOpt.get();
                    return ResponseEntity.ok(Map.of(
                            "authenticated", true,
                            "email", user.getEmail(),
                            "userId", user.getId()
                    ));
                }
            }

            return ResponseEntity.ok(Map.of("authenticated", false));

        } catch (Exception e) {
            logger.error("Auth status check failed", e);
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
    }


    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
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
        userRepository.save(existing);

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
        Optional<User> requesterOpt = userRepository.findByEmail(requesterEmail);

        // If no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete users!");
        }

        // If user to be deleted does NOT exist
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        userRepository.deleteById(id);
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
        Optional<User> requesterOpt = userRepository.findByEmail(requesterEmail);

        // If no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can create admins!");
        }

        // Check if user exists
        Optional<User> userOpt = userRepository.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        // Update user
        User user = userOpt.get();
        user.setAdmin(true);
        userRepository.save(user);
        return ResponseEntity.ok("User promoted to admin.");
    }



    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam("token") String token) {
        String email = jwtUtil.extractEmail(token);
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty() || userOpt.get().getVerificationToken() == null) {
            System.out.println("pipi");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
        }
        User user = userOpt.get();
        if (!jwtUtil.validateToken(token) || !token.equals(user.getVerificationToken())) {
            System.out.println("part");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
        }
        user.setVerificationToken(null);
        user.setVerified(true);
        userRepository.save(user);
        System.out.println("cacaca");
        return ResponseEntity.status(HttpStatus.CREATED).body("Email successfully verified!");
    }
}