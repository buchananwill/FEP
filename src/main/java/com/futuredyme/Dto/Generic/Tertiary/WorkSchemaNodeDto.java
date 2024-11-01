package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSchemaNode}
 */
@Getter
@GenerateZodSchema
@Builder
public class WorkSchemaNodeDto implements Serializable, DtoWrapper<WorkSchemaNode, WorkSchemaNodeDto, Long>, LongIdentifiable {

    @NotNull(message = "dominanceFactor missing")
    private final Float dominanceFactor;
    @NotNull(message = "priority missing")
    private final Float priority;

    private final List<Long> workSchemaNodeAssignmentIds;
    @Nullable
    private final Long carouselOptionId;
    private final Long id;
    @Nullable
    private final Long knowledgeDomainId;
    @Nullable
    private final Long knowledgeLevelId;
    @Nullable
    @Size(min = 1, max = 50)
    private final String name;
    @Nullable
    private final Long carouselGroupId;
    @Nullable
    private final Long carouselId;
    @Nullable
    private final Long workProjectSeriesSchemaId;

    private final WorkSchemaNodeTypes resolutionMode;

    private final ChildrenCollectionType childrenAs;

    /**
     * Needed for Jackson
     * */
    public WorkSchemaNodeDto(
            Float dominanceFactor,
            Float priority,
            List<Long> workSchemaNodeAssignmentIds,
            @Nullable Long carouselOptionId,
            Long id,
            @Nullable Long knowledgeDomainId,
            @Nullable Long knowledgeLevelId,
            String name,
            @Nullable Long carouselGroupId,
            @Nullable Long carouselId,
            @Nullable Long workProjectSeriesSchemaId,
            WorkSchemaNodeTypes resolutionMode,
            ChildrenCollectionType childrenAs
    ) {

        this.dominanceFactor = dominanceFactor;
        this.priority = priority;
        this.workSchemaNodeAssignmentIds = workSchemaNodeAssignmentIds;
        this.carouselOptionId = carouselOptionId;
        this.id = id;
        this.knowledgeDomainId = knowledgeDomainId;
        this.knowledgeLevelId = knowledgeLevelId;
        this.name = name;
        this.carouselGroupId = carouselGroupId;
        this.carouselId = carouselId;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.resolutionMode = resolutionMode;
        this.childrenAs = childrenAs;
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeriesSchemaId, id, name, knowledgeLevelId, knowledgeDomainId, carouselId, carouselGroupId, workSchemaNodeAssignmentIds);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSchemaNodeDto entity = (WorkSchemaNodeDto) o;
        return Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.knowledgeLevelId, entity.knowledgeLevelId) &&
                Objects.equals(this.knowledgeDomainId, entity.knowledgeDomainId) &&
                Objects.equals(this.carouselId, entity.carouselId) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId) &&
                Objects.equals(this.workSchemaNodeAssignmentIds, entity.workSchemaNodeAssignmentIds);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "knowledgeLevelId = " + knowledgeLevelId + ", " +
                "knowledgeDomainId = " + knowledgeDomainId + ", " +
                "carouselId = " + carouselId + ", " +
                "carouselGroupId = " + carouselGroupId + ", " +
                "workSchemaNodeAssignmentIds = " + workSchemaNodeAssignmentIds + ")";
    }

    @Override
    public WorkSchemaNodeDto unWrapDto() {
        return this;
    }


}