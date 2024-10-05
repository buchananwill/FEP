package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import lombok.Builder;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * DTO for {@link KnowledgeLevelSeries}
 */
@GenerateZodSchema
@Builder
public class KnowledgeLevelSeriesDto implements Serializable, DtoWrapper<KnowledgeLevelSeries, KnowledgeLevelSeriesDto,Long> {
    private final Long id;
    private final String name;
    @Nullable
    private final String knowledgeLevelDescriptor;
    private final List<KnowledgeLevelDto> knowledgeLevels;

    public KnowledgeLevelSeriesDto(Long id, String name, @Nullable String knowledgeLevelDescriptor,
                                   List<KnowledgeLevelDto> knowledgeLevels) {
        this.name = name;
        this.id = id;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
        this.knowledgeLevels = knowledgeLevels;
    }

    public static KnowledgeLevelSeriesDto extract(KnowledgeLevelSeries knowledgeLevelSeries) {
        return knowledgeLevelSeries.convertToDto();
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }


    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnowledgeLevelSeriesDto entity = (KnowledgeLevelSeriesDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.knowledgeLevelDescriptor, entity.knowledgeLevelDescriptor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, knowledgeLevelDescriptor);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ", " +
                "knowledgeLevelDescriptor = " + knowledgeLevelDescriptor + ")";
    }

    @Override
    public KnowledgeLevelSeriesDto unWrapDto() {
        return this;
    }


    public List<KnowledgeLevelDto> getKnowledgeLevels() {
        return knowledgeLevels;
    }
}