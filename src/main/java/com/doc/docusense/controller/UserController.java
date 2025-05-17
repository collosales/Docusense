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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<String> login(@RequestParam String email, @RequestParam String password) {
        User user = userService.authenticate(email, password);
        return user != null
            ? new ResponseEntity<>("Login successful", HttpStatus.OK)
            : new ResponseEntity<>("Invalid credentials", HttpStatus.UNAUTHORIZED);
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

    @GetMapping("/department")
    public ResponseEntity<List<User>> getUsersByDepartment(@RequestParam Dept dept) {
        return new ResponseEntity<>(userService.getUsersByDept(dept), HttpStatus.OK);
    }

    @GetMapping("/office")
    public ResponseEntity<List<User>> getUsersByOffice(@RequestParam String location) {
        return new ResponseEntity<>(userService.getUsersByOffice(location), HttpStatus.OK);
    }

    @GetMapping("/role")
    public ResponseEntity<List<User>> getUsersByCompanyRole(@RequestParam String role) {
        return new ResponseEntity<>(userService.getUsersByCompanyRole(role), HttpStatus.OK);
    }

    @PutMapping("/{email}")
    public ResponseEntity<User> updateUser(@PathVariable String email, @RequestBody User updatedUser) {
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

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

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@RequestParam String requesterEmail, @PathVariable Long id) {
        // call should look like this: /api/users/3?requesterEmail=admin@gmail.com
        Optional<User> requesterOpt = userRepository.findByEmail(requesterEmail);

        // if no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete users!");
        }

        // if user to be deleted does NOT exist
        if (!userRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted successfully.");
    }

    @PutMapping("/promote/{id}")
    public ResponseEntity<String> promoteToAdmin(@RequestParam String requesterEmail, @PathVariable Long id) {
        // call should look like this: /api/users/3/promote?requesterEmail=admin@gmail.com
        Optional<User> requesterOpt = userRepository.findByEmail(requesterEmail);

        // if no email provided for admin check OR if not admin
        if (requesterOpt.isEmpty() || !requesterOpt.get().isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can create admins!");
        }

        // check if user exists
        Optional<User> userOpt = userRepository.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        // update user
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