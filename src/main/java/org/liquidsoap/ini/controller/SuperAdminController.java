package org.liquidsoap.ini.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.dto.request.CreateAdminRequest;
import org.liquidsoap.ini.dto.response.AdminUserResponse;
import org.liquidsoap.ini.service.AdminManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/super-admin/admins")
@RequiredArgsConstructor
public class SuperAdminController {

    private final AdminManagementService adminManagementService;

    @PostMapping
    public ResponseEntity<AdminUserResponse> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminManagementService.createAdmin(request));
    }

    @GetMapping
    public ResponseEntity<Page<AdminUserResponse>> listAdministrativeUsers(Pageable pageable) {
        return ResponseEntity.ok(adminManagementService.listAdministrativeUsers(pageable));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<AdminUserResponse> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(adminManagementService.deactivateAdmin(id));
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<AdminUserResponse> reactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(adminManagementService.reactivateAdmin(id));
    }
}
