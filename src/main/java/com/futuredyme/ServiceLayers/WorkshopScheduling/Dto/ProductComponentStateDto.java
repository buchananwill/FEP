package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponentState;
import com.futuredyme.Data.Generic.Physical.State.Transformation;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ProductComponentState}
 */
@GenerateZodSchema
public final class ProductComponentStateDto implements Serializable, LongIdentifiable {
    @Serial
    private static final long serialVersionUID = 0L;
    private final String description;
    private final TransformationDto transformation;
    private final Long id;
    private final Long entityId;
    private final String entityName;
    private final Long referenceId;
    private final String referenceName;

    public String getDescription() {
        return description;
    }

    public TransformationDto getTransformation() {
        return transformation;
    }

    public Long getId() {
        return id;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getEntityName() {
        return entityName;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public String getReferenceName() {
        return referenceName;
    }

    /**
     *
     */
    public ProductComponentStateDto(String description, TransformationDto transformation, Long id, Long entityId,
                                    String entityName, Long referenceId,
                                    String referenceName) {
        this.description = description;
        this.transformation = transformation;
        this.id = id;
        this.entityId = entityId;
        this.entityName = entityName;
        this.referenceId = referenceId;
        this.referenceName = referenceName;
    }

    public static ProductComponentStateDto extract(ProductComponentState productComponentState) {
        Transformation state = productComponentState.getState();
        return new ProductComponentStateDto(
                productComponentState.getDescription(),
                TransformationDto.extract(state),
                productComponentState.getId(),
                productComponentState.getEntity().getId(),
                productComponentState.getEntity().getName(),
                productComponentState.getReference().getId(),
                productComponentState.getReference().getName()
        );
    }


    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ProductComponentStateDto) obj;
        return Objects.equals(this.description, that.description) &&
                Objects.equals(this.transformation, that.transformation) &&
                Objects.equals(this.id, that.id) &&
                Objects.equals(this.entityId, that.entityId) &&
                Objects.equals(this.entityName, that.entityName) &&
                Objects.equals(this.referenceId, that.referenceId) &&
                Objects.equals(this.referenceName, that.referenceName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(description, transformation, id, entityId, entityName, referenceId, referenceName);
    }

    @Override
    public String toString() {
        return "ProductComponentStateDto[" +
                "description=" + description + ", " +
                "transformation=" + transformation + ", " +
                "getId=" + id + ", " +
                "entityId=" + entityId + ", " +
                "entityName=" + entityName + ", " +
                "referenceId=" + referenceId + ", " +
                "referenceName=" + referenceName + ']';
    }

}