package org.liquidsoap.ini.service;

import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.customException.AdminUserNotFoundException;
import org.liquidsoap.ini.customException.CannotManageSuperAdminException;
import org.liquidsoap.ini.customException.EmailAlreadyExistsException;
import org.liquidsoap.ini.dto.request.CreateAdminRequest;
import org.liquidsoap.ini.dto.response.AdminUserResponse;
import org.liquidsoap.ini.model.AuthProvider;
import org.liquidsoap.ini.model.Role;
import org.liquidsoap.ini.model.User;
import org.liquidsoap.ini.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminUserResponse createAdmin(CreateAdminRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User admin = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .authProvider(AuthProvider.LOCAL)
                .role(Role.ADMIN)
                .isActive(true)
                .build();

        return toResponse(userRepository.save(admin));
    }

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> listAdministrativeUsers(Pageable pageable) {
        return userRepository.findByRoleIn(List.of(Role.ADMIN, Role.SUPER_ADMIN), pageable)
                .map(this::toResponse);
    }

    @Transactional
    public AdminUserResponse deactivateAdmin(UUID adminId) {
        return setActiveStatus(adminId, false);
    }

    @Transactional
    public AdminUserResponse reactivateAdmin(UUID adminId) {
        return setActiveStatus(adminId, true);
    }

    private AdminUserResponse setActiveStatus(UUID adminId, boolean active) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new AdminUserNotFoundException(adminId));

        if (admin.getRole() != Role.ADMIN) {
            throw new CannotManageSuperAdminException();
        }

        admin.setActive(active);
        return toResponse(userRepository.save(admin));
    }

    private AdminUserResponse toResponse(User user) {
        return new AdminUserResponse(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.isActive(), user.getCreatedAt()
        );
    }
}