package com.futuredyme.Dto.Generic.Types;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import lombok.Builder;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetRoleType}
 */
@GenerateZodSchema
@Builder
public class AssetRoleTypeDto implements Serializable, TypeDto<AssetRoleType, AssetRoleTypeDto> {
    private final Long id;
    private final String name;

    public AssetRoleTypeDto(Long id, String name) {
        this.name = name;
        this.id = id;
    }

    public static AssetRoleTypeDto extract(AssetRoleType assetRoleType) {
        return new AssetRoleTypeDto(
                assetRoleType.getId(), assetRoleType.getName()
        );
    }


    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetRoleTypeDto entity = (AssetRoleTypeDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ")";
    }

    @Override
    public AssetRoleTypeDto unWrapDto() {
        return this;
    }
}