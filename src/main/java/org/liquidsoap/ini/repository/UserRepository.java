package org.liquidsoap.ini.repository;

import org.liquidsoap.ini.model.Role;
import org.liquidsoap.ini.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByGoogleSubject(String googleSubject);
    boolean existsByEmail(String email);
    Page<User> findByRoleIn(java.util.List<Role> roles, Pageable pageable);
}