package com.doc.docusense.service;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService implements UserDetailsService {
    @Autowired
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final NotificationService notificationService;

    @Autowired
    public UserService(UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder,
                       NotificationService notificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }

    /**
     * Retrieves all users from the repository.
     * @return a list of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Registers a new user in the system by mapping the data from the UserRegistrationDTO to a User entity.
     * Validates the provided department and encodes the password.
     * Sets the user as unverified and generates a verification token.
     * Saves the user and returns the persisted entity.
     *
     * @param dto UserRegistrationDTO containing the new user's data
     * @return the newly created and persisted User entity
     * @throws IllegalArgumentException if the provided department is invalid
     */
    @Transactional
    public User registerNewUser(UserRegistrationDTO dto) {
        User newUser = new User();
        newUser.setEmail(dto.getEmail());
        newUser.setFirstName(dto.getFirstName());
        newUser.setSurname(dto.getSurname());
        newUser.setPhoneNumber(dto.getPhoneNumber());
        newUser.setOfficeLocation(dto.getOfficeLocation());
        newUser.setCompanyRole(dto.getCompanyRole());

        // if (newUser.getId() == null) newUser.setId((long) 123);

        try {
            newUser.setDept(Dept.valueOf(String.valueOf(dto.getDept())));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid department: " + dto.getDept());
        }

        newUser.setHashPassword(passwordEncoder.encode(dto.getPassword()));
        newUser.setAdmin(false);
        newUser.setVerified(true);  // was false earlier, but should not be

        String verificationToken = JwtTokenUtil.generateToken(dto.getEmail());
        newUser.setVerificationToken(verificationToken);

        User savedUser = userRepository.save(newUser);
        userRepository.flush(); // Force immediate persistence

        // Added logging to check what's happening
        System.out.println("User saved with ID: " + savedUser.getId());

        // Generate notification
        Notification notif = new Notification();
        notif.setRecipient(savedUser);
        notif.setDocument(null);
        notif.setMessage("🎉 Welcome to DocuSense, " + savedUser.getFirstName() + "! Your account has been created.");
        notif.setRead(false);
        notif.setNotified_at(LocalDateTime.now());

        notificationService.createNotification(notif);

        return savedUser;
    }

    /**
     * Loads a user's details by their email (username) for authentication purposes.
     *
     * @param username the email of the user
     * @return UserDetails containing the user's email, hashed password, and assigned roles
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user = userRepository.findByEmail(username);
        if (user.isPresent()) {
            var userObj = user.get();

            String role = userObj.isAdmin() ? "ADMIN" : "USER";

            return org.springframework.security.core.userdetails.User.builder()
                    .username(userObj.getEmail())
                    .password(userObj.getHashPassword())
                    .roles(role) // Spring will prefix with ROLE_
                    .build();
        } else {
            throw new UsernameNotFoundException(username);
        }
    }

    /**
     * Authenticates a user by verifying email and password.
     * @param email the user's email address
     * @param password the plaintext password to verify
     * @return the authenticated User if credentials are valid
     */
    public User authenticate(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getHashPassword())) {
                return user;
            }
        }
        System.out.println("nu e user");
        return null;
    }

    /**
     * Retrieves a list of users belonging to a department.
     * @param dept the department to filter users by
     * @return list of users in the specified department
     */
    public List<User> getUsersByDept(Dept dept) {
        return userRepository.findByDept(dept);
    }

    /**
     * Retrieves a list of users based on their office location.
     * @param location the office location to filter users by
     * @return list of users at the specified office location
     */
    public List<User> getUsersByOffice(String location) {
        return userRepository.findByOfficeLocation(location);
    }

    /**
     * Retrieves a list of users by their company role.
     * @param role the company role to filter users by
     * @return list of users with the specified company role
     */
    public List<User> getUsersByCompanyRole(String role) {
        return userRepository.findByCompanyRole(role);
    }

    /**
     * Finds a user by their unique ID.
     * @param id user ID
     * @return an Optional containing the User if found
     */
    public Optional<User> getUserById(long id) {
        return userRepository.getUserById(id);
    }

    /**
     * Validates if the user identified by the given ID is either an admin or can make workflows
     * @param id the user ID to validate
     * @return true if the user is admin or if they can make workflows
     */
    public boolean validate(long id) {
        Optional<User> opt = userRepository.getUserById(id);
        if(opt.isEmpty())
            return false;
        User u = opt.get();
        return u.isAdmin() || u.isCanMW();
    }

    /**
     * Checks if a user exists by their ID.
     * @param id the user ID to check
     * @return true if the user exists
     */
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    /**
     * Deletes a user by their email address.
     * @param email the email of the user to delete
     */
    public void deleteByEmail(String email) {
        userRepository.deleteByEmail(email);
    }

    /**
     * Creates and saves a new user from the provided registration DTO.
     * @param userDto the user registration data transfer object
     * @return the saved User entity
     */
    public User saveUser(UserRegistrationDTO userDto) {
        // 1. Create new user
        User newUser = new User();
        //newUser.setId(null);
        newUser.setEmail(userDto.getEmail().toLowerCase().trim()); // Normalize email
        newUser.setFirstName(userDto.getFirstName().trim());
        newUser.setPhoneNumber(userDto.getPhoneNumber() != null ? userDto.getPhoneNumber().trim() : null);
        newUser.setOfficeLocation(userDto.getOfficeLocation() != null ? userDto.getOfficeLocation().trim() : null);
        newUser.setDept(userDto.getDept());
        newUser.setCompanyRole(userDto.getCompanyRole() != null ? userDto.getCompanyRole().trim() : null);

        // 2. Encode password
        String encodedPassword = passwordEncoder.encode(userDto.getPassword());
        newUser.setHashPassword(encodedPassword);

        // 3. Set admin-created user properties
        newUser.setVerified(true); // Admin-created users are auto-verified
        newUser.setVerificationToken(null); // No verification needed
        newUser.setAdmin(false); // Default to non-admin (change if creating admin intentionally)
        newUser.setActive(true);
        return userRepository.save(newUser);
    }

    /**
     * Updates an existing user entity
     * @param user the user entity to update
     * @return the updated User entity
     */
    public User update(User user){
        return userRepository.save(user);
    }

    /**
     * Updates a user from the data provided in the registration DTO
     * @param dto the user registration DTO containing updated user info
     * @return the updated User entity
     */
    public User updateFromDTO(UserRegistrationDTO dto){
        User user = userRepository.findByEmail(dto.getEmail()).get();
        user.setFirstName(dto.getFirstName().trim());
        user.setPhoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null);
        user.setOfficeLocation(dto.getOfficeLocation() != null ? dto.getOfficeLocation().trim() : null);
        user.setDept(dto.getDept());
        user.setCompanyRole(dto.getCompanyRole() != null ? dto.getCompanyRole().trim() : null);
        user.setHashPassword(passwordEncoder.encode(dto.getPassword()));
        return userRepository.save(user);
    }

    /**
     * Finds a user by their email
     * @param email the email to search for
     * @return an Optional containing the User if found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Checks if a user exists with the given email
     * @param email the email to check
     * @return true if a user exists with the email
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
