package com.campus.campus_event_management_system.repository;

import com.campus.campus_event_management_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// We only write the method NAMES. Spring creates the SQL, e.g. findByEmail -> WHERE email = ?
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByStudentId(String studentId);
    long countByRole(String role);
}
