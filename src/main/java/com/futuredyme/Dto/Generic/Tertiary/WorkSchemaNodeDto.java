package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link WorkSchemaNode}
 */
@GenerateZodSchema
public class WorkSchemaNodeDto implements Serializable, DtoWrapper<WorkSchemaNode, WorkSchemaNodeDto, Long> {
    private final UUID workProjectSeriesSchemaId;
    private final Long id;
    private final String name;
    private final Long knowledgeLevelId;
    private final Long knowledgeDomainId;
    private final UUID carouselId;
    private final UUID carouselGroupId;
    private final List<Long> workSchemaNodeAssignmentIds;
    private final Long carouselOptionId;
    private final Boolean allowBundle;
    private final Float priority;
    private final Float dominanceFactor;

    public WorkSchemaNodeDto(UUID workProjectSeriesSchemaId, Long id, String name, Long knowledgeLevelId, Long knowledgeDomainId, UUID carouselId, UUID carouselGroupId, List<Long> workSchemaNodeAssignmentIds,
                             Long carouselOptionId,
                             Boolean allowBundle,
                             Float priority,
                             Float dominanceFactor) {
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.id = id;
        this.name = name;
        this.knowledgeLevelId = knowledgeLevelId;
        this.knowledgeDomainId = knowledgeDomainId;
        this.carouselId = carouselId;
        this.carouselGroupId = carouselGroupId;
        this.workSchemaNodeAssignmentIds = workSchemaNodeAssignmentIds;
        this.carouselOptionId = carouselOptionId;
        this.allowBundle = allowBundle;
        this.priority = priority;
        this.dominanceFactor = dominanceFactor;
    }

    private WorkSchemaNodeDto(Builder builder) {
        this.workProjectSeriesSchemaId = builder.workProjectSeriesSchemaId;
        this.id = builder.id;
        this.name = builder.name;
        this.knowledgeLevelId = builder.knowledgeLevelId;
        this.knowledgeDomainId = builder.knowledgeDomainId;
        this.carouselId = builder.carouselId;
        this.carouselGroupId = builder.carouselGroupId;
        this.workSchemaNodeAssignmentIds = builder.workSchemaNodeAssignmentIds;
        this.carouselOptionId = builder.carouselOptionId;
        this.allowBundle = builder.allowBundle;
        this.priority = builder.priority;
        this.dominanceFactor = builder.dominanceFactor;
    }

    public static class Builder {
        public Long carouselOptionId;
        private UUID workProjectSeriesSchemaId;
        private Long id;
        private String name;
        private Long knowledgeLevelId;
        private Long knowledgeDomainId;
        private UUID carouselId;
        private UUID carouselGroupId;
        private List<Long> workSchemaNodeAssignmentIds;
        private Boolean allowBundle;
        private Float priority;
        private Float dominanceFactor;

        public Builder withWorkProjectSeriesSchemaId(UUID workProjectSeriesSchemaId) {
            this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
            return this;
        }

        public Builder withAllowBundle(Boolean allowBundle) {
            this.allowBundle = allowBundle;
            return this;
        }

        public Builder withPriority(Float priority) {
            this.priority = priority;
            return this;
        }

        public Builder withDominanceFactor(Float dominanceFactor) {
            this.dominanceFactor = dominanceFactor;
            return this;
        }

        public Builder withId(Long id) {
            this.id = id;
            return this;
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withKnowledgeLevelId(Long knowledgeLevelId) {
            this.knowledgeLevelId = knowledgeLevelId;
            return this;
        }

        public Builder withKnowledgeDomainId(Long knowledgeDomainId) {
            this.knowledgeDomainId = knowledgeDomainId;
            return this;
        }

        public Builder withCarouselId(UUID carouselId) {
            this.carouselId = carouselId;
            return this;
        }
        public Builder withCarouselOptionId(Long carouselOptionId) {
            this.carouselOptionId = carouselOptionId;
            return this;
        }

        public Builder withCarouselGroupId(UUID carouselGroupId) {
            this.carouselGroupId = carouselGroupId;
            return this;
        }

        public Builder withWorkSchemaNodeAssignmentIds(List<Long> workSchemaNodeAssignmentIds) {
            this.workSchemaNodeAssignmentIds = workSchemaNodeAssignmentIds;
            return this;
        }

        public WorkSchemaNodeDto build() {
            return new WorkSchemaNodeDto(this);
        }
    }


    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getKnowledgeLevelId() {
        return knowledgeLevelId;
    }

    public Long getKnowledgeDomainId() {
        return knowledgeDomainId;
    }

    public UUID getCarouselId() {
        return carouselId;
    }

    public UUID getCarouselGroupId() {
        return carouselGroupId;
    }

    public List<Long> getWorkSchemaNodeAssignmentIds() {
        return workSchemaNodeAssignmentIds;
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
    public int hashCode() {
        return Objects.hash(workProjectSeriesSchemaId, id, name, knowledgeLevelId, knowledgeDomainId, carouselId, carouselGroupId, workSchemaNodeAssignmentIds);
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

    public Long getCarouselOptionId() {
        return carouselOptionId;
    }

    public Boolean getAllowBundle() {
        return allowBundle;
    }

    public Float getPriority() {
        return priority;
    }

    public Float getDominanceFactor() {
        return dominanceFactor;
    }
}