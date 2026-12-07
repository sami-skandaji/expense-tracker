package com.expensetracker.auth.authentication;

import com.expensetracker.auth.authentication.dto.LoginRequest;
import com.expensetracker.auth.authentication.dto.TokenResponse;
import com.expensetracker.auth.user.AppUser;
import com.expensetracker.auth.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthenticationService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyHash;

    public AuthenticationService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        // Hash factice : voir la méthode login
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing-protection");
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Optional<AppUser> user = users.findByEmailAndDeletedAtIsNull(email);

        // On vérifie toujours un mot de passe, même si l'email n'existe pas :
        // le temps de réponse est identique et ne révèle pas quels emails sont inscrits
        String hash = user.map(AppUser::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !passwordMatches) {
            throw new InvalidCredentialsException();
        }
        return tokenService.issueToken(user.get());
    }

    @Transactional(readOnly = true)
    public AppUser currentUser(UUID userId) {
        return users.findById(userId)
                .filter(user -> user.getDeletedAt() == null)
                .orElseThrow(() -> new InvalidCredentialsException("Utilisateur introuvable"));
    }
}