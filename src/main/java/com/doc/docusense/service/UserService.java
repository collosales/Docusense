package com.doc.docusense.service;

import com.doc.docusense.commons.User;
import com.doc.docusense.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired  // constructor-based injection
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists.");
        }
        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> getUserById(long id) {
        return userRepository.getUserById(id);
    }

    public User authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> user.getHashPassword().equals(password))        //check hashed password
                .orElse(null);
    }

    /**
     * Validates a user is permitted to create a workflow
     * @param id id of user
     * @return if the user is authorised or not
     * For now, only admins are allowed to create a workflow
     * In the future, I will update it with another way for other authorised users
     */
    public boolean validate(long id){
        return userRepository.getUserById(id).get().isAdmin();
    }

}