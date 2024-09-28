package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ui.ColorDto;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

/**
 * DTO for {@link KnowledgeDomain}
 */
@GenerateZodSchema
public class KnowledgeDomainDto implements Serializable, DtoWrapper<KnowledgeDomain, KnowledgeDomainDto, Long>, LongIdentifiable {
    private final Long id;
    private final String name;
    @Nullable
    private final String shortCode;
    @Nullable
    private final ColorDto color;

    public KnowledgeDomainDto(Long id, String name,
                              @Nullable String shortCode,
                              @Nullable ColorDto color) {
        this.id = id;
        this.name = name;
        this.shortCode = shortCode;
        this.color = color;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnowledgeDomainDto entity = (KnowledgeDomainDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id,
                name);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ")";
    }

    public static KnowledgeDomainDto extract(KnowledgeDomain knowledgeDomain) {
        return new KnowledgeDomainDto(
                knowledgeDomain.getId(),
                knowledgeDomain.getName(),
                knowledgeDomain.getShortCode(),
                Optional.ofNullable(knowledgeDomain.getColor()).map(SelfSerializing::convertToDto).orElse(null)
        );
    }

    @Override
    public KnowledgeDomainDto unWrapDto() {
        return this;
    }

    @Nullable
    public String getShortCode() {
        return shortCode;
    }

    public String shortCodeOrName() {
        return Optional.ofNullable(shortCode).orElse(name);
    }

    @Nullable
    public ColorDto getColor() {
        return color;
    }
}