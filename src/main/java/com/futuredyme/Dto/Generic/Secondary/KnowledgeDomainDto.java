package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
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

    public KnowledgeDomainDto(Long id, String name,
                              @Nullable String shortCode) {
        this.id = id;
        this.name = name;
        this.shortCode = shortCode;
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
                knowledgeDomain.getShortCode()
        );
    }

    @Override
    public KnowledgeDomainDto unWrapDto() {
        return this;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String shortCodeOrName() {
        return Optional.ofNullable(shortCode).orElse(name);
    }
}