package com.doc.docusense.commons;

import com.doc.docusense.commons.Admin;
import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Person;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    @Test
    void isAdmin(){
        Person person = new Admin("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        assertTrue(person.isAdmin());
    }


}