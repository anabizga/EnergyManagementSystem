package com.example.demo.repositories;

import com.example.demo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    @Query(value = "SELECT u " +
            "FROM User u " +
            "WHERE u.credential.id = :credentialId ")
    Optional<User> findByCredentialID(@Param("credentialId") UUID credentialId);
}
