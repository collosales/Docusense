package com.doc.docusense.repos;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findBySurname(String surname);

    // primary key = String (email)
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> getUserById(long id);

    Optional<User> getUserByEmail(String email);

    List<User> findByDept(Dept dept);

    List<User> findByOfficeLocation(String officeLocation);

    List<User> findByCompanyRole(String companyRole);

    void deleteByEmail(String email);
}
