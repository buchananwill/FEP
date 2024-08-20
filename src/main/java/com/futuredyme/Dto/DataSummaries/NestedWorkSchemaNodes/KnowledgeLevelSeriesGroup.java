package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;

import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelSeriesGroup implements DeliveryAllocationBase, NodeWithChildren {
    private final WorkTaskTypeNameDto workTaskTypeName;
    private final KnowledgeLevelSeriesDto knowledgeLevelSeries;
    private final List<KnowledgeLevelGroup> children;
    private final CycleDto cycleDto;
    private String id;
    public KnowledgeLevelSeriesGroup(
            String id,
            WorkTaskTypeNameDto workTaskTypeName,
            KnowledgeLevelSeriesDto knowledgeLevelSeries,
            List<KnowledgeLevelGroup> children,
            CycleDto cycleDto
    ) {
        this.id = id;
        this.workTaskTypeName = workTaskTypeName;
        this.knowledgeLevelSeries = knowledgeLevelSeries;
        this.children = children;
        this.cycleDto = cycleDto;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getType() {
        return "knowledgeLevelSeriesGroup";
    }

    public WorkTaskTypeNameDto getWorkTaskTypeName() {
        return workTaskTypeName;
    }

    public KnowledgeLevelSeriesDto getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    public List<KnowledgeLevelGroup> getChildren() {
        return children;
    }

    public CycleDto getCycleDto() {
        return cycleDto;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, workTaskTypeName, knowledgeLevelSeries, children, cycleDto);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeLevelSeriesGroup) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.workTaskTypeName, that.workTaskTypeName) &&
                Objects.equals(this.knowledgeLevelSeries, that.knowledgeLevelSeries) &&
                Objects.equals(this.children, that.children) &&
                Objects.equals(this.cycleDto, that.cycleDto);
    }

    @Override
    public String toString() {
        return "KnowledgeLevelSeriesGroup[" +
                "id=" + id + ", " +
                "workTaskTypeName=" + workTaskTypeName + ", " +
                "knowledgeLevelSeries=" + knowledgeLevelSeries + ", " +
                "children=" + children + ", " +
                "cycleDto=" + cycleDto + ']';
    }

}