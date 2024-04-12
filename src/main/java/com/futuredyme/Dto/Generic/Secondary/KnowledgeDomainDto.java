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
    private final Long serviceCategoryId;
    private final String knowledgeDomainDescriptor;
    private final String name;

    private final int workTaskTypeCount;

    public KnowledgeDomainDto(Long id, Long serviceCategoryId, String serviceCategoryKnowledgeDomainDescriptor, String name, int workTaskTypeCount) {
        this.id = id;
        this.serviceCategoryId = serviceCategoryId;
        this.knowledgeDomainDescriptor = serviceCategoryKnowledgeDomainDescriptor;
        this.name = name;
        this.workTaskTypeCount = workTaskTypeCount;
    }

    public Long getId() {
        return id;
    }

    public Long getServiceCategoryId() {
        return serviceCategoryId;
    }

    public String getKnowledgeDomainDescriptor() {
        return knowledgeDomainDescriptor;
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
                Objects.equals(this.serviceCategoryId, entity.serviceCategoryId) &&
                Objects.equals(this.knowledgeDomainDescriptor, entity.knowledgeDomainDescriptor) &&
                Objects.equals(this.name, entity.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, serviceCategoryId, knowledgeDomainDescriptor, name);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "serviceCategoryId = " + serviceCategoryId + ", " +
                "serviceCategoryKnowledgeDomainDescriptor = " + knowledgeDomainDescriptor + ", " +
                "name = " + name + ")";
    }

    public static KnowledgeDomainDto extract(KnowledgeDomain knowledgeDomain) {
        return new KnowledgeDomainDto(
                knowledgeDomain.getId(),
                knowledgeDomain.getServiceCategory().getId(),
                knowledgeDomain.getServiceCategory().getKnowledgeDomainDescriptor(),
                knowledgeDomain.getName(),
                knowledgeDomain.getWorkTaskTypes().size());
    }

    public int getWorkTaskTypeCount() {
        return workTaskTypeCount;
    }

    @Override
    public KnowledgeDomainDto unWrapDto() {
        return this;
    }
}