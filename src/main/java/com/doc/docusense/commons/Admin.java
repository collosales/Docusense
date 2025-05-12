package com.doc.docusense.commons;

import jakarta.persistence.Entity;

@Entity
public class Admin extends Person{

    protected Admin(){}

    public Admin(String email, String firstName, String surname, String phoneNumber, String officeLocation, Dept dept, String companyRole, String hashPassword) {
        this.email = email;
        this.firstName = firstName;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.officeLocation = officeLocation;
        this.dept = dept;
        this.companyRole = companyRole;
        this.hashPassword = hashPassword;
    }

}
