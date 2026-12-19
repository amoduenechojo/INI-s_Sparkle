package org.liquidsoap.ini.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.customException.AccountLinkingRequiredException;
import org.liquidsoap.ini.customException.EmailAlreadyExistsException;
import org.liquidsoap.ini.dto.request.GoogleAuthRequest;
import org.liquidsoap.ini.dto.request.LoginRequest;
import org.liquidsoap.ini.dto.request.RegisterRequest;
import org.liquidsoap.ini.dto.response.AuthResponse;
import org.liquidsoap.ini.dto.response.UserResponse;
import org.liquidsoap.ini.model.AuthProvider;
import org.liquidsoap.ini.model.Role;
import org.liquidsoap.ini.model.User;
import org.liquidsoap.ini.repository.UserRepository;
import org.liquidsoap.ini.security.GoogleTokenVerifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleTokenVerifier googleTokenVerifier;


    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .authProvider(AuthProvider.LOCAL)
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();

        user = userRepository.save(user);
        return issueAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (user.getPasswordHash() == null ||
                !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("This account has been deactivated");
        }

        return issueAuthResponse(user);
    }

    @Transactional
    public AuthResponse googleAuth(GoogleAuthRequest request) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(request.idToken());

        String googleSubject = payload.getSubject();
        String email = payload.getEmail();

        User user = userRepository.findByGoogleSubject(googleSubject).orElse(null);

        if (user == null) {
            // 2. No Google-linked account yet — check whether the email already
            //    belongs to a LOCAL account. Per the PRD, we do not silently
            //    merge; we tell the caller to use their password instead.
            User existingLocal = userRepository.findByEmail(email).orElse(null);
            if (existingLocal != null) {
                throw new AccountLinkingRequiredException(email);
            }

            user = User.builder()
                    .firstName((String) payload.get("given_name"))
                    .lastName((String) payload.get("family_name"))
                    .email(email)
                    .googleSubject(googleSubject)
                    .authProvider(AuthProvider.GOOGLE)
                    .role(Role.CUSTOMER)
                    .isActive(true)
                    .build();
            user = userRepository.save(user);
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException("This account has been deactivated");
        }

        return issueAuthResponse(user);
    }

    private AuthResponse issueAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        UserResponse userResponse = new UserResponse(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.getAuthProvider(), user.isActive()
        );
        return AuthResponse.of(token, userResponse);
    }
}
