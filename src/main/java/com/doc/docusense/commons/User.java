package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
@Getter
@Setter
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "firstName")
    private String firstName;

    @Column(name = "surname")
    private String surname;

    @Column(name = "phoneNumber", unique = true)
    private String phoneNumber;

    @Column(name = "officeLocation")
    private String officeLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "dept", nullable = false)
    private Dept dept;

    @Column(name = "companyRole")
    private String companyRole;

    @Column(name = "hashPassword")
    private String hashPassword;

    @Column(name = "admin")
    private boolean admin;

    @Column(name = "isVerified")
    private boolean isVerified;

    @Column(name = "verificationToken")
    private String verificationToken;

    @Column(name = "isActive")
    private boolean isActive = true;

    @Column(name = "canMW")
    private boolean canMW = false;

    // OAuth2 Google Authentication fields
    @Column(name = "googleId")
    private String googleId;

    @Column(name = "profilePictureUrl")
    private String profilePictureUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "authProvider", nullable = false)
    private AuthProvider authProvider = AuthProvider.LOCAL;

    // JWT Token fields
    @Column(name = "refreshToken")
    private String refreshToken;

    @Column(name = "tokenVersion")
    private Long tokenVersion = 0L;

    // Constructor with user details
    public User(String email, String firstName, String surname, String phoneNumber, String officeLocation, Dept dept,
                String companyRole, String hashPassword) {
        this.email = email;
        this.firstName = firstName;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.officeLocation = officeLocation;
        this.dept = dept;
        this.companyRole = companyRole;
        this.hashPassword = hashPassword;
        this.admin = false;
    }

    // Constructor for OAuth2 Google users
    public User(String email, String firstName, String surname, String googleId, String profilePictureUrl,
                Dept dept, String companyRole, AuthProvider authProvider) {
        this.email = email;
        this.firstName = firstName;
        this.surname = surname;
        this.googleId = googleId;
        this.profilePictureUrl = profilePictureUrl;
        this.dept = dept;
        this.companyRole = companyRole;
        this.admin = false;
        this.authProvider = authProvider;
        this.isVerified = true; // Google users are automatically verified
    }

    // Empty constructor
    public User() {
    }

    /**
     * Checks whether the current user is a standard user and not an admin.
     * @return boolean representing status of user
     */
    public boolean isUser() {
        return !admin;
    }

    /**
     * String converting method
     * @return string representation of User
     */
    @Override
    public String toString() {
        String person = "Person";
        if (isUser()) {
            person = "User";
        } else if (admin) {
            person = "Admin";
        }
        return person + " is given by " +
            "email: '" + email + '\'' +
            ", firstName: '" + firstName + '\'' +
            ", surname: '" + surname + '\'' +
            ", phoneNumber: '" + phoneNumber + '\'' +
            ", office location: '" + officeLocation + '\'' +
            ", department: " + dept +
            ", company role: '" + companyRole + '\'' +
            ", auth provider: " + authProvider +
            " and hashed password: '" + hashPassword + '\'';
    }

    // Enum for Authentication Providers
    public enum AuthProvider {
        LOCAL,
        GOOGLE
    }
}