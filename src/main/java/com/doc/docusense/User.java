package com.doc.docusense;

import jakarta.persistence.Entity;

@Entity
public class User extends Person{


    @Override
    public String toString() {
        return "User has " +
                "id " + id +
                ", username '" + username + '\'' +
                "and password '" + password + '\'';
    }
}
