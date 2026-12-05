package com.expensetracker.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<AppUser, UUID> {

    // Les emails sont enregistrés en minuscules : la comparaison est donc directe
    boolean existsByEmailAndDeletedAtIsNull(String email);

    Optional<AppUser> findByEmailAndDeletedAtIsNull(String email);
}