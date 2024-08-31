package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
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
    private final Long knowledgeLevelSeriesId;

    public KnowledgeLevelDto(Long id, String name, Integer levelOrdinal, Long knowledgeLevelSeriesId) {
        this.name = name;
        this.id = id;
        this.levelOrdinal = levelOrdinal;
        this.knowledgeLevelSeriesId = knowledgeLevelSeriesId;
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

    public Long getKnowledgeLevelSeriesId() {
        return knowledgeLevelSeriesId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnowledgeLevelDto entity = (KnowledgeLevelDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.levelOrdinal, entity.levelOrdinal) &&
                Objects.equals(this.knowledgeLevelSeriesId, entity.knowledgeLevelSeriesId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, levelOrdinal, knowledgeLevelSeriesId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ", " +
                "levelOrdinal = " + levelOrdinal + ", " +
                "knowledgeLevelSeriesId = " + knowledgeLevelSeriesId + ", " +
                "knowledgeLevelDescriptor = " + ")";
    }

    public static KnowledgeLevelDto extract(KnowledgeLevel knowledgeLevel) {
        return new KnowledgeLevelDto(
                knowledgeLevel.getId(), knowledgeLevel.getName(),
                knowledgeLevel.getLevelOrdinal(),
                knowledgeLevel.getKnowledgeLevelSeries().getId()
        );
    }

    @Override
    public KnowledgeLevelDto unWrapDto() {
        return this;
    }
}