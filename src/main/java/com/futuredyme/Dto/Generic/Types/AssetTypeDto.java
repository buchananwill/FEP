package com.futuredyme.Dto.Generic.Types;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Physical.Asset.AssetType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link com.futuredyme.Entities.Physical.Asset.AssetType}
 */
@GenerateZodSchema
public class AssetTypeDto implements Serializable, TypeDto<AssetType, AssetTypeDto> {
    private final Long id;
    private final String name;
    private final boolean isMoveable;

    public AssetTypeDto(Long id, String name, boolean isMoveable) {
        this.id = id;
        this.name = name;
        this.isMoveable = isMoveable;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean getIsMoveable() {
        return isMoveable;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetTypeDto entity = (AssetTypeDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.isMoveable, entity.isMoveable);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, isMoveable);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "isMoveable = " + isMoveable + ")";
    }

    @Override
    public AssetTypeDto unWrapDto() {
        return this;
    }
}