package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

/**
 * DTO for {@link KnowledgeDomain}
 */
@GenerateZodSchema
@EqualsAndHashCode(of = {"id", "name"})
public class KnowledgeDomainDto implements Serializable, DtoWrapper<KnowledgeDomain, KnowledgeDomainDto, Long>, LongIdentifiable {
    @Getter
    private final Long id;
    @Getter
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

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ")";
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