package com.doc.docusense;

import jakarta.persistence.Entity;

@Entity
public class Admin extends Person{

    @Override
    public String toString() {
        return "Admin has " +
                "id " + id +
                ", username '" + username + '\'' +
                "and password '" + password + '\'';
    }
}
