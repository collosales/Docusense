package com.doc.docusense.dto;

import com.doc.docusense.commons.Dept;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class UserRegistrationDTO {
    private String firstName;
    private String surname;
    private String email;
    private String password;
    private String confirmPassword;
    private String phoneNumber;
    private String officeLocation;
    private String companyRole;
    private Dept dept;

    public UserRegistrationDTO() {
    }

    public UserRegistrationDTO(String firstName, String surname, String email,
                               String password, String confirmPassword, Dept dept) {
        this.firstName = firstName;
        this.surname = surname;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.dept = dept;
    }

    public UserRegistrationDTO(String firstName, String surname, String email,
                               String password, String confirmPassword, String phoneNumber, String officeLocation, String companyRole, Dept dept) {
        this.firstName = firstName;
        this.surname = surname;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.phoneNumber = phoneNumber;
        this.officeLocation = officeLocation;
        this.companyRole = companyRole;
        this.dept = dept;
    }
}