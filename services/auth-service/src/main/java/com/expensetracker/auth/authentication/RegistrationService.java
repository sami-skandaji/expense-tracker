package com.expensetracker.auth.authentication;

import com.expensetracker.auth.authentication.dto.RegisterRequest;
import com.expensetracker.auth.user.AppUser;
import com.expensetracker.auth.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {
        // Email normalisé : Sami@Mail.com et sami@mail.com sont le même compte
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (users.existsByEmailAndDeletedAtIsNull(email)) {
            throw new EmailAlreadyUsedException();
        }

        AppUser user = new AppUser(
                email,
                passwordEncoder.encode(request.password()),
                request.displayName().trim());

        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // Deux inscriptions simultanées : l'index unique de la base a tranché
            throw new EmailAlreadyUsedException();
        }
    }
}