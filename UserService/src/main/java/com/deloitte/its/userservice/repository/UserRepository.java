// filename: repository/UserRepository.java
package com.deloitte.its.userservice.repository;

import com.deloitte.its.userservice.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JpaRepository<User, Integer> gives us save(), findById(), findAll() ... with no SQL.
 * (User = the entity, Integer = the type of its primary key.)
 * The two methods below are "derived queries": Spring reads the method NAME and writes the SQL.
 */
public interface UserRepository extends JpaRepository<User, Integer> {

    /** true if the email is already used (sign-up check). */
    boolean existsByEmail(String email);

    /** finds a user by email; Optional = "might be empty" (login). */
    Optional<User> findByEmail(String email);
}
