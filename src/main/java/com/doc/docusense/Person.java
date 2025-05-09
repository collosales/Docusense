package com.doc.docusense;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public abstract class Person{

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public long id;

    public String username;

    public String hashPassword;

    public Dept dept;

    protected Person() {}

    public Person(long id, String username, String password){
        this.id = id;
        this.username = username;
        this.hashPassword = password;
    }

    public Person(long id, String username, String password, Dept dept){
        this.id = id;
        this.username = username;
        this.hashPassword = password;
        this.dept = dept;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return hashPassword;
    }

    public void setPassword(String password) {
        this.hashPassword = password;
    }

    public Dept getDept() {
        return dept;
    }

    public void setDept(Dept dept) {
        this.dept = dept;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return id == person.id && Objects.equals(username, person.username) && Objects.equals(hashPassword, person.hashPassword);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, hashPassword);
    }

    @Override
    public String toString() {
        return "Person has" +
                "id " + id +
                ", username '" + username + '\'' +
                "and password '" + hashPassword + '\'';
    }
}
