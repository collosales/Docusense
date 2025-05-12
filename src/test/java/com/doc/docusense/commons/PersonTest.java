package com.doc.docusense.commons;

import com.doc.docusense.commons.Admin;
import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Person;
import com.doc.docusense.commons.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {
    @Test
    void getEmail() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("harshm1624@gmail.com", person.getEmail());
    }

    @Test
    void setEmail() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("harshm1624@gmail.com", person.getEmail());
        person.setEmail("HarshK.Mishra@student.tudelft.nl");
        assertEquals("HarshK.Mishra@student.tudelft.nl", person.getEmail());
    }

    @Test
    void getFirstName() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Harsh", person.getFirstName());
    }

    @Test
    void setFirstName() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Harsh", person.getFirstName());
        person.setFirstName("Hans");
        assertEquals("Hans", person.getFirstName());
    }

    @Test
    void getSurname() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Mishra", person.getSurname());
    }

    @Test
    void setSurname() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Mishra", person.getSurname());
        person.setSurname("Einstein");
        assertEquals("Einstein", person.getSurname());
    }

    @Test
    void getPhoneNumber() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("+123456789", person.getPhoneNumber());
    }

    @Test
    void setPhoneNumber() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("+123456789", person.getPhoneNumber());
        person.setPhoneNumber("+125436978");
        assertEquals("+125436978", person.getPhoneNumber());
    }

    @Test
    void getOfficeLocation() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Amsterdam", person.getOfficeLocation());
    }

    @Test
    void setOfficeLocation() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Amsterdam", person.getOfficeLocation());
        person.setOfficeLocation("Zurich");
        assertEquals("Zurich", person.getOfficeLocation());
    }

    @Test
    void getCompanyRole() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("CEO", person.getCompanyRole());
    }

    @Test
    void setCompanyRole() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("CEO", person.getCompanyRole());
        person.setCompanyRole("CTO");
        assertEquals("CTO", person.getCompanyRole());
    }

    @Test
    void getHashPassword() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("hashpassword@123", person.getHashPassword());
    }

    @Test
    void setHashPassword() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("hashpassword@123", person.getHashPassword());
        person.setHashPassword("HashPassword!");
        assertEquals("HashPassword!", person.getHashPassword());
    }

    @Test
    void getDept() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals(Dept.FINANCIAL, person.getDept());
    }

    @Test
    void setDept() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals(Dept.FINANCIAL, person.getDept());
        person.setDept(Dept.LEGAL);
        assertEquals(Dept.LEGAL, person.getDept());
    }

    @Test
    void testToStringUser() {
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("User is given by email: 'harshm1624@gmail.com', firstName: 'Harsh', surname: 'Mishra', phoneNumber: '+123456789', office location: 'Amsterdam', department: FINANCIAL, company role: 'CEO' and hashed password: 'hashpassword@123'", person.toString());
    }

    @Test
    void testToStringAdmin() {
        Person person = new Admin("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("Admin is given by email: 'harshm1624@gmail.com', firstName: 'Harsh', surname: 'Mishra', phoneNumber: '+123456789', office location: 'Amsterdam', department: FINANCIAL, company role: 'CEO' and hashed password: 'hashpassword@123'", person.toString());
    }
}