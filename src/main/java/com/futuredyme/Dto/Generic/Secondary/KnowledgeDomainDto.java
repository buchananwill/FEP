package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link KnowledgeDomain}
 */
@GenerateZodSchema
public class KnowledgeDomainDto implements Serializable, DtoWrapper<KnowledgeDomain, KnowledgeDomainDto, Long> {
    private final Long id;
    private final String name;

    public KnowledgeDomainDto(Long id, String name) {
        this.id = id;
        this.name = name;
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
                knowledgeDomain.getName()
        );
    }

    @Override
    public KnowledgeDomainDto unWrapDto() {
        return this;
    }
}