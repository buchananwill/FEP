package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ServiceCategory}
 */
@GenerateZodSchema
public class ServiceCategoryDto implements Serializable, DtoWrapper<ServiceCategory, ServiceCategoryDto,Long> {
    private final String name;
    private final Long id;
    private final String knowledgeDomainDescriptor;
    private final String knowledgeLevelDescriptor;

    public ServiceCategoryDto(Long id, String name, String knowledgeDomainDescriptor, String knowledgeLevelDescriptor) {
        this.name = name;
        this.id = id;
        this.knowledgeDomainDescriptor = knowledgeDomainDescriptor;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    public static ServiceCategoryDto extract(ServiceCategory serviceCategory) {
        return new ServiceCategoryDto(
                serviceCategory.getId(), serviceCategory.getName(),
                serviceCategory.getKnowledgeDomainDescriptor(),
                serviceCategory.getKnowledgeLevelDescriptor()
        );
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public String getKnowledgeDomainDescriptor() {
        return knowledgeDomainDescriptor;
    }

    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ServiceCategoryDto entity = (ServiceCategoryDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.knowledgeDomainDescriptor, entity.knowledgeDomainDescriptor) &&
                Objects.equals(this.knowledgeLevelDescriptor, entity.knowledgeLevelDescriptor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, knowledgeDomainDescriptor, knowledgeLevelDescriptor);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ", " +
                "knowledgeDomainDescriptor = " + knowledgeDomainDescriptor + ", " +
                "knowledgeLevelDescriptor = " + knowledgeLevelDescriptor + ")";
    }

    @Override
    public ServiceCategoryDto unWrapDto() {
        return this;
    }
}