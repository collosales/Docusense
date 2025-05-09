package commons;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;


@Entity
public abstract class Person{

    @Id
    @Email
    @NotBlank
    @Column(unique = true)
    protected String email;
    protected String firstName;
    protected String surname;
    protected String phoneNumber;
    protected String officeLocation;
    protected Dept dept;
    protected String companyRole; //or can you have different roles inside the company
    protected String hashPassword;

    protected Person() {}

    public Person(String email, String firstName, String surname, String phoneNumber, String officeLocation, Dept dept, String companyRole, String hashPassword) {
        this.email = email;
        this.firstName = firstName;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.officeLocation = officeLocation;
        this.dept = dept;
        this.companyRole = companyRole;
        this.hashPassword = hashPassword;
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
        return (this instanceof Admin);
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
