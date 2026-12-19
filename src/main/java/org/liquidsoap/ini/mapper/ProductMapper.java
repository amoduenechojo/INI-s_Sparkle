package org.liquidsoap.ini.mapper;

import org.liquidsoap.ini.dto.response.AdminProductResponse;
import org.liquidsoap.ini.dto.response.ProductResponse;
import org.liquidsoap.ini.model.Product;

public class ProductMapper {

    public ProductResponse toCustomerResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStockQuantity() > 0
        );
    }

    public AdminProductResponse toAdminResponse(Product product) {
        return new AdminProductResponse(
                product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStockQuantity(), product.getImageUrl(),
                product.isAvailable(), product.getCreatedAt(), product.getUpdatedAt()
        );
    }
}
