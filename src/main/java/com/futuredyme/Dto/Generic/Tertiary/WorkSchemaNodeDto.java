package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSchemaNode}
 */
@GenerateZodSchema
@Builder
public class WorkSchemaNodeDto implements Serializable, DtoWrapper<WorkSchemaNode, WorkSchemaNodeDto, Long>, LongIdentifiable {
    @NotNull(message = "allowBundle missing")
    private final Boolean allowBundle;
    @NotNull(message = "preferCarousel missing")
    private final Boolean preferCarousel;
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

    /**
     * Needed for Jackson
     * */
    public WorkSchemaNodeDto(Boolean allowBundle, Boolean preferCarousel, Float dominanceFactor, Float priority, List<Long> workSchemaNodeAssignmentIds, @Nullable Long carouselOptionId, Long id, @Nullable Long knowledgeDomainId, @Nullable Long knowledgeLevelId, String name, @Nullable Long carouselGroupId, @Nullable Long carouselId, @Nullable Long workProjectSeriesSchemaId, WorkSchemaNodeTypes resolutionMode) {
        this.allowBundle = allowBundle;
        this.preferCarousel = preferCarousel;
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
        this.preferCarousel = builder.preferCarousel;
        this.resolutionMode = builder.resolutionMode;
    }

    public WorkSchemaNodeTypes getResolutionMode() {
        return resolutionMode;
    }

    public Long getWorkProjectSeriesSchemaId() {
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

    public Long getCarouselId() {
        return carouselId;
    }

    public Long getCarouselGroupId() {
        return carouselGroupId;
    }

    public List<Long> getWorkSchemaNodeAssignmentIds() {
        return workSchemaNodeAssignmentIds;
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

    public Boolean getPreferCarousel() {
        return preferCarousel;
    }

    public static class Builder {
        public WorkSchemaNodeTypes resolutionMode;
        private Long carouselOptionId;
        private Long workProjectSeriesSchemaId;
        private Long id;
        private String name;
        private Long knowledgeLevelId;
        private Long knowledgeDomainId;
        private Long carouselId;
        private Long carouselGroupId;
        private List<Long> workSchemaNodeAssignmentIds;
        private Boolean allowBundle;
        private Float priority;
        private Float dominanceFactor;
        private Boolean preferCarousel;

        public Builder withWorkProjectSeriesSchemaId(Long workProjectSeriesSchemaId) {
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

        public Builder withCarouselId(Long carouselId) {
            this.carouselId = carouselId;
            return this;
        }
        public Builder withCarouselOptionId(Long carouselOptionId) {
            this.carouselOptionId = carouselOptionId;
            return this;
        }

        public Builder withCarouselGroupId(Long carouselGroupId) {
            this.carouselGroupId = carouselGroupId;
            return this;
        }

        public Builder withWorkSchemaNodeAssignmentIds(List<Long> workSchemaNodeAssignmentIds) {
            this.workSchemaNodeAssignmentIds = workSchemaNodeAssignmentIds;
            return this;
        }

        public Builder withPreferCarousel(Boolean preferCarousel) {
            this.preferCarousel = preferCarousel;
            return this;
        }
        public Builder withResolutionMode(WorkSchemaNodeTypes resolutionMode) {
            this.resolutionMode = resolutionMode;
            return this;
        }


        public WorkSchemaNodeDto build() {
            return new WorkSchemaNodeDto(this);
        }
    }

    public static WorkSchemaNodeDto buildWithName(String name) {
        return new WorkSchemaNodeDto.Builder()
                .withName(name)
                .build();
    }
}