package com.futuredyme.ServiceLayers.Dto.Workshop;

import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponent;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link Product}
 */
@GenerateZodSchema
public class ProductDto implements Serializable, DtoWrapper<Product, ProductDto> {
    private final Long id;
    private final Integer quantityInStock;
    private final String productCode;
    private final String name;
    private final Double physicalAttributesLength;
    private final Double physicalAttributesHeight;
    private final Double physicalAttributesDepth;
    private final Double physicalAttributesWeight;
    private final Long productTypeId;
    private final String productTypeName;
    private final List<Long> productComponentIds;

    public ProductDto(Long id, Integer quantityInStock, String productCode, String name, Double physicalAttributesLength, Double physicalAttributesHeight, Double physicalAttributesDepth, Double physicalAttributesWeight, Long productTypeId, String productTypeName, List<Long> productComponentIds) {
        this.id = id;
        this.quantityInStock = quantityInStock;
        this.productCode = productCode;
        this.name = name;
        this.physicalAttributesLength = physicalAttributesLength;
        this.physicalAttributesHeight = physicalAttributesHeight;
        this.physicalAttributesDepth = physicalAttributesDepth;
        this.physicalAttributesWeight = physicalAttributesWeight;
        this.productTypeId = productTypeId;
        this.productTypeName = productTypeName;
        this.productComponentIds = productComponentIds;
    }

    public static ProductDto extract(Product product) {
        return new ProductDto(
                product.getId(),
                product.getQuantityInStock(),
                product.getProductCode(),
                product.getName(),
                product.getLength(),
                product.getHeight(),
                product.getDepth(),
                product.getWeight(),
                product.getProductType().getId(),
                product.getProductType().getName(),
                product.getProductComponents().stream().map(ProductComponent::getId).toList()
        );
    }

    public Long getId() {
        return id;
    }

    public Integer getQuantityInStock() {
        return quantityInStock;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getName() {
        return name;
    }

    public Double getPhysicalAttributesLength() {
        return physicalAttributesLength;
    }

    public Double getPhysicalAttributesHeight() {
        return physicalAttributesHeight;
    }

    public Double getPhysicalAttributesDepth() {
        return physicalAttributesDepth;
    }

    public Double getPhysicalAttributesWeight() {
        return physicalAttributesWeight;
    }

    public Long getProductTypeId() {
        return productTypeId;
    }

    public String getProductTypeName() {
        return productTypeName;
    }

    public List<Long> getProductComponentIds() {
        return productComponentIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDto entity = (ProductDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.quantityInStock, entity.quantityInStock) &&
                Objects.equals(this.productCode, entity.productCode) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.physicalAttributesLength, entity.physicalAttributesLength) &&
                Objects.equals(this.physicalAttributesHeight, entity.physicalAttributesHeight) &&
                Objects.equals(this.physicalAttributesDepth, entity.physicalAttributesDepth) &&
                Objects.equals(this.physicalAttributesWeight, entity.physicalAttributesWeight) &&
                Objects.equals(this.productTypeId, entity.productTypeId) &&
                Objects.equals(this.productTypeName, entity.productTypeName) &&
                Objects.equals(this.productComponentIds, entity.productComponentIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, quantityInStock, productCode, name, physicalAttributesLength, physicalAttributesHeight, physicalAttributesDepth, physicalAttributesWeight, productTypeId, productTypeName, productComponentIds);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "quantityInStock = " + quantityInStock + ", " +
                "productCode = " + productCode + ", " +
                "name = " + name + ", " +
                "physicalAttributesLength = " + physicalAttributesLength + ", " +
                "physicalAttributesWidth = " + physicalAttributesHeight + ", " +
                "physicalAttributesDepth = " + physicalAttributesDepth + ", " +
                "physicalAttributesWeight = " + physicalAttributesWeight + ", " +
                "productTypeId = " + productTypeId + ", " +
                "productTypeName = " + productTypeName + ", " +
                "productComponentIds = " + productComponentIds + ")";
    }

    @Override
    public ProductDto unWrapDto() {
        return this;
    }
}