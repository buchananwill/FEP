package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link KnowledgeLevel}
 */
@GenerateZodSchema
public class KnowledgeLevelDto implements Serializable, DtoWrapper<KnowledgeLevel, KnowledgeLevelDto, Long> {
    private final String name;
    private final Long id;
    private final Integer levelOrdinal;
    private final Long serviceCategoryId;
    private final String knowledgeLevelDescriptor;

    private final Integer workTaskTypeCount;

    public KnowledgeLevelDto(Long id, String name, Integer levelOrdinal, Long serviceCategoryId, String knowledgeLevelDescriptor, Integer workTaskTypeCount) {
        this.name = name;
        this.id = id;
        this.levelOrdinal = levelOrdinal;
        this.serviceCategoryId = serviceCategoryId;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
        this.workTaskTypeCount = workTaskTypeCount;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public Integer getLevelOrdinal() {
        return levelOrdinal;
    }

    public Long getServiceCategoryId() {
        return serviceCategoryId;
    }

    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnowledgeLevelDto entity = (KnowledgeLevelDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.levelOrdinal, entity.levelOrdinal) &&
                Objects.equals(this.serviceCategoryId, entity.serviceCategoryId) &&
                Objects.equals(this.knowledgeLevelDescriptor, entity.knowledgeLevelDescriptor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, levelOrdinal, serviceCategoryId, knowledgeLevelDescriptor);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ", " +
                "levelOrdinal = " + levelOrdinal + ", " +
                "serviceCategoryId = " + serviceCategoryId + ", " +
                "serviceCategoryKnowledgeLevelDescriptor = " + knowledgeLevelDescriptor + ")";
    }

    public static KnowledgeLevelDto extract(KnowledgeLevel knowledgeLevel) {
        return new KnowledgeLevelDto(
                knowledgeLevel.getId(), knowledgeLevel.getName(),
                knowledgeLevel.getLevelOrdinal(),
                knowledgeLevel.getServiceCategory().getId(),
                knowledgeLevel.getServiceCategory().getKnowledgeLevelDescriptor(),
                knowledgeLevel.getWorkTaskTypes().size());
    }

    public Integer getWorkTaskTypeCount() {
        return workTaskTypeCount;
    }

    @Override
    public KnowledgeLevelDto unWrapDto() {
        return this;
    }
}