package com.doc.docusense.commons;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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

    @Column(name = "hashPassword", nullable = false)
    private String hashPassword;

    @Column(name = "admin")
    private boolean admin;

    @Column(name = "isVerified")
    private boolean isVerified;

    @Column(name = "verificationToken")
    private String verificationToken;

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

    public User() {

    }

//    public void setVerificationToken(String verificationToken) {
//        this.verificationToken = verificationToken;
//    }
//
//    public boolean isVerified() {
//        return isVerified;
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public void setEmail(String email) {
//        this.email = email;
//    }
//
//    public String getFirstName() {
//        return firstName;
//    }
//
//    public void setFirstName(String firstName) {
//        this.firstName = firstName;
//    }
//
//    public String getSurname() {
//        return surname;
//    }
//
//    public void setSurname(String surname) {
//        this.surname = surname;
//    }
//
//    public String getPhoneNumber() {
//        return phoneNumber;
//    }
//
//    public void setPhoneNumber(String phoneNumber) {
//        this.phoneNumber = phoneNumber;
//    }
//
//    public String getOfficeLocation() {
//        return officeLocation;
//    }
//
//    public void setOfficeLocation(String officeLocation) {
//        this.officeLocation = officeLocation;
//    }
//
//    public String getCompanyRole() {
//        return companyRole;
//    }
//
//    public void setCompanyRole(String companyRole) {
//        this.companyRole = companyRole;
//    }
//
//    public String getHashPassword() {
//        return hashPassword;
//    }
//
//    public void setHashPassword(String hashPassword) {
//        this.hashPassword = hashPassword;
//    }
//
//    public Dept getDept() {
//        return dept;
//    }
//
//    public void setDept(Dept dept) {
//        this.dept = dept;
//    }

    public boolean isUser() {
        return true;
    }

    //    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof Person that)) return false;
//        return getEmail().equals(that.getEmail())
//                && getFirstName().equals(that.getFirstName())
//                && getSurname().equals(that.getSurname())
//                && getPhoneNumber().equals(that.getPhoneNumber())
//                && getOfficeLocation().equals(that.getOfficeLocation())
//                && getDept() == that.getDept()
//                && getCompanyRole().equals(that.getCompanyRole())
//                && getHashPassword().equals(that.getHashPassword());
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(email, firstName, surname, phoneNumber, officeLocation, dept, companyRole, hashPassword);
//    }

    @Override
    public String toString() {
        String person = "Person";
        if (isUser()) {
            person = "User";
        } else if (isAdmin()) {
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
            " and hashed password: '" + hashPassword + '\'';
    }

    public long getId() {
        return id;
    }
}
