package org.liquidsoap.ini.service;


import lombok.RequiredArgsConstructor;
import org.liquidsoap.ini.customException.ProductNotFoundException;
import org.liquidsoap.ini.dto.request.ProductRequest;
import org.liquidsoap.ini.dto.response.AdminProductResponse;
import org.liquidsoap.ini.dto.response.ProductResponse;
import org.liquidsoap.ini.mapper.ProductMapper;
import org.liquidsoap.ini.model.Product;
import org.liquidsoap.ini.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public Page<ProductResponse> browseAvailable(Pageable pageable) {
        return productRepository.findByDeletedFalseAndAvailableTrue(pageable)
                .map(productMapper::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getAvailableById(UUID id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return productMapper.toCustomerResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<AdminProductResponse> listForAdmin(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable)
                .map(productMapper::toAdminResponse);
    }

    @Transactional
    public AdminProductResponse create(ProductRequest request) {
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .imageUrl(request.imageUrl())
                .available(request.available())
                .build();
        return productMapper.toAdminResponse(productRepository.save(product));
    }

    @Transactional
    public AdminProductResponse update(UUID id, ProductRequest request) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setImageUrl(request.imageUrl());
        product.setAvailable(request.available());

        return productMapper.toAdminResponse(productRepository.save(product));
    }

    // Soft delete only — the PRD requires historical orders to keep
    // referencing the product row, so we deactivate rather than remove it.
    @Transactional
    public void softDelete(UUID id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setDeleted(true);
        product.setAvailable(false);
        productRepository.save(product);
    }
}
