package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ServiceCategory}
 */
@GenerateZodSchema
public class ServiceCategoryDto implements Serializable {
    private final String name;
    private final Long id;
    private final String knowledgeDomainDescriptor;
    private final String knowledgeLevelDescriptor;

    public ServiceCategoryDto(String name, Long id, String knowledgeDomainDescriptor, String knowledgeLevelDescriptor) {
        this.name = name;
        this.id = id;
        this.knowledgeDomainDescriptor = knowledgeDomainDescriptor;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    public static ServiceCategoryDto extract(ServiceCategory serviceCategory) {
        return new ServiceCategoryDto(
                serviceCategory.getName(),
                serviceCategory.getId(),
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
}