package com.doc.docusense.repos;

import com.doc.docusense.commons.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findBySurname(String surname);

    // primary key = String (email)
    Optional<User> findByEmail(String email);   //find user by email

    boolean existsByEmail(String email);        //checks if user already exists

    Optional<User> getUserById(long id);
}
