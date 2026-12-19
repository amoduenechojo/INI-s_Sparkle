package org.liquidsoap.ini.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.dto.request.ProductRequest;
import org.liquidsoap.ini.dto.response.AdminProductResponse;
import org.liquidsoap.ini.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {


    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<AdminProductResponse>> list(Pageable pageable) {
        return ResponseEntity.ok(productService.listForAdmin(pageable));
    }

    @PostMapping
    public ResponseEntity<AdminProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminProductResponse> update(
            @PathVariable UUID id, @Valid @RequestBody ProductRequest request
    ) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        productService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
