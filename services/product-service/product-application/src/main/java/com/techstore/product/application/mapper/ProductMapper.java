package com.techstore.product.application.mapper;

import com.techstore.product.application.dto.ProductResponse;
import com.techstore.product.domain.entity.Product;
import org.mapstruct.*;

/**
 * MapStruct mapper for Product entity <-> DTOs
 */
@Mapper(componentModel = "default", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "price", source = "product.price.amount")
    @Mapping(target = "currency", source = "product.price.currency.currencyCode")
    @Mapping(target = "status", source = "product.status")
    @Mapping(target = "available", expression = "java(product.isAvailable())")
    ProductResponse toResponse(Product product);

}
