package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import org.javatozod.GenerateZodSchema;

import java.util.Objects;

/**
 * <strong>This naming convention mirrors the D3 Links objects.</strong>
 */
@GenerateZodSchema
public final class ClosureDto implements LongIdentifiable{
    private final Long id;
    private final String closureType;
    private final Long target;
    private final Long source;
    private final Integer value;
    private final Float weighting;

    /**
     *
     */
    public ClosureDto(
            Long id, // Id of the closure
            String closureType, // T.class
            Long target, // Parent
            Long source, // Child
            Integer value, // Closure depth
            Float weighting
    ) {
        this.id = id;
        this.closureType = closureType;
        this.target = target;
        this.source = source;
        this.value = value;
        this.weighting = weighting;
    }


    public static ClosureDto extractWithLongId(Closure<? extends LongIdentifiable, ? extends LongIdentifiable> closure) {
        return new ClosureDto(
                closure.getId(),
                closure.getClass().getTypeName(),
                closure.getParent().getId(),
                closure.getChild().getId(),
                closure.getDepth(),
                closure.getWeighting()
        );
    }

    public Long getId() {
        return id;
    }

    public String getClosureType() {
        return closureType;
    }

    public Long getTarget() {
        return target;
    }

    public Long getSource() {
        return source;
    }

    public Integer getValue() {
        return value;
    }

    public Float getWeighting() {
        return weighting;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ClosureDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.closureType, that.closureType) &&
                Objects.equals(this.target, that.target) &&
                Objects.equals(this.source, that.source) &&
                Objects.equals(this.value, that.value) &&
                Objects.equals(this.weighting, that.weighting);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, closureType, target, source, value, weighting);
    }

    @Override
    public String toString() {
        return "ClosureDto[" +
                "id=" + id + ", " +
                "closureType=" + closureType + ", " +
                "target=" + target + ", " +
                "source=" + source + ", " +
                "value=" + value + ", " +
                "weighting=" + weighting + ']';
    }

}
