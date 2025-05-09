package com.doc.docusense;

import jakarta.persistence.Entity;

@Entity
public class Admin extends Person{

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && (o instanceof Admin);
    }

    @Override
    public String toString() {
        return "Admin has " +
                "id " + id +
                ", username '" + username + '\'' +
                "and password '" + hashPassword + '\'';
    }
}
