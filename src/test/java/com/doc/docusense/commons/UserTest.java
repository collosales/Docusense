package com.doc.docusense.commons;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    public void testParameterizedConstructor() {
        String email = "user@example.com";
        String firstName = "John";
        String surname = "Doe";
        String googleId = "google-123";
        String profilePictureUrl = "http://example.com/pic.jpg";
        Dept dept = Dept.FINANCIAL;
        String companyRole = "Developer";
        User.AuthProvider authProvider = User.AuthProvider.GOOGLE;

        User user = new User(email, firstName, surname, googleId, profilePictureUrl, dept, companyRole, authProvider);
        assertEquals(email, user.getEmail());
        assertEquals(firstName, user.getFirstName());
        assertEquals(surname, user.getSurname());
        assertEquals(googleId, user.getGoogleId());
        assertEquals(profilePictureUrl, user.getProfilePictureUrl());
        assertEquals(dept, user.getDept());
        assertEquals(companyRole, user.getCompanyRole());
        assertEquals(authProvider, user.getAuthProvider());
        assertFalse(user.isAdmin());
        assertTrue(user.isVerified());
    }

    @Test
    public void testNoArgsConstructor() {
        User user = new User();
        assertNull(user.getEmail());
        assertNull(user.getFirstName());
        assertNull(user.getSurname());
        assertNull(user.getGoogleId());
        assertNull(user.getProfilePictureUrl());
        assertNull(user.getDept());
        assertNull(user.getCompanyRole());
        assertFalse(user.isAdmin());
        assertFalse(user.isVerified());
    }


}