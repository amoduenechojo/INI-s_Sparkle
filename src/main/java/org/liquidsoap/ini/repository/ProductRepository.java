package org.liquidsoap.ini.repository;

import org.liquidsoap.ini.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Page<Product> findByDeletedFalseAndAvailableTrue(Pageable pageable);

    Optional<Product> findByIdAndDeletedFalse(UUID id);
    Page<Product> findByDeletedFalse(Pageable pageable);
}
