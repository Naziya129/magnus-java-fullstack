
package com.magnus.magnus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.magnus.magnus.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Check whether an email already exists
    boolean existsByEmailIgnoreCase(String email);

    // Find a user using email address
    Optional<User> findByEmailIgnoreCase(String email);

    // Search users by name or email
    List<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName, String email);
}
