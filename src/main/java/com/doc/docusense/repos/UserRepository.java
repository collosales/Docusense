package com.doc.docusense.repos;

import com.doc.docusense.commons.User;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    Optional<User> findByUsername(String username);
    // primary key = String (email)
    Optional<User> findByEmail(String email);   //find user by email
    boolean existsByEmail(String email);        //checks if user already exists
}
