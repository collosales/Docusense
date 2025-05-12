package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
@Table(name = "USER")
@Getter
@Setter
@DiscriminatorValue("USER")
public class User{

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private int id;
    @Column(name = "email", nullable = false, unique = true)
    protected String email;
    @Column(name = "firstName")
    protected String firstName;
    @Column(name = "surname")
    protected String surname;
    @Column(name = "phoneNumber", unique = true)
    protected String phoneNumber;
    @Column(name = "officeLocation")
    protected String officeLocation;
    @Column(name = "dept", nullable = false)
    protected Dept dept;
    @Column(name = "companyRole")
    protected String companyRole;
    @Column(name = "hashPassword", nullable = false)
    protected String hashPassword;
    @Column(name = "admin")
    protected boolean admin;

    public User(String email, String firstName, String surname, String phoneNumber, String officeLocation, Dept dept, String companyRole, String hashPassword) {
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getOfficeLocation() {
        return officeLocation;
    }

    public void setOfficeLocation(String officeLocation) {
        this.officeLocation = officeLocation;
    }

    public String getCompanyRole() {
        return companyRole;
    }

    public void setCompanyRole(String companyRole) {
        this.companyRole = companyRole;
    }

    public String getHashPassword() {
        return hashPassword;
    }

    public void setHashPassword(String hashPassword) {
        this.hashPassword = hashPassword;
    }

    public Dept getDept() {
        return dept;
    }

    public void setDept(Dept dept) {
        this.dept = dept;
    }

    public boolean isUser(){
        return (this instanceof User);
    }

    public boolean isAdmin(){
        return admin;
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
        if (isUser()){
            person = "User";
        } else if (isAdmin()){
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
}
