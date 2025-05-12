package com.doc.docusense.commons;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Person;
import com.doc.docusense.commons.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void isUser(){
        Person person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertTrue(person.isUser());
    }

}