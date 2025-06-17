package com.doc.docusense.commons;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserTest {

    @Test
    public void isUser(){
        User person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertTrue(person.isUser());
    }

    @Test
    void testToStringUser() {
        User person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertEquals("User is given by email: 'harshm1624@gmail.com', firstName: 'Harsh', surname: 'Mishra', phoneNumber: '+123456789', office location: 'Amsterdam', department: FINANCIAL, company role: 'CEO', auth provider: LOCAL and hashed password: 'hashpassword@123'", person.toString());
    }

    @Test
    void testToStringAdmin() {
        User person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        person.setAdmin(true);
        assertEquals("Admin is given by email: 'harshm1624@gmail.com', firstName: 'Harsh', surname: 'Mishra', phoneNumber: '+123456789', office location: 'Amsterdam', department: FINANCIAL, company role: 'CEO', auth provider: LOCAL and hashed password: 'hashpassword@123'", person.toString());
    }


}