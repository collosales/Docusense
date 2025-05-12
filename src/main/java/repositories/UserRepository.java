package repositories;

import commons.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    // primary key = String (email)
    Optional<User> findByEmail(String email);   //find user by email
    boolean existsByEmail(String email);        //checks if user already exists
}
