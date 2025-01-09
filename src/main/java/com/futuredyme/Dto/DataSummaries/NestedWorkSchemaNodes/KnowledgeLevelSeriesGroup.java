package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryDto;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelSeriesGroup<T extends KnowledgeTreeNode> implements KnowledgeTreeNode, NodeWithChildren<KnowledgeLevelGroup<T>> {

    private final KnowledgeLevelSeriesDto knowledgeLevelSeries;
    @Nullable
    private final String organizationTypeName;
    private final List<KnowledgeLevelGroup<T>> children;
    private final WorkTypeCategoryDto workTypeCategoryDto;
    @Nullable
    private final CycleDto cycle;
    private String path;

    public KnowledgeLevelSeriesGroup(
            String path,
            KnowledgeLevelSeriesDto knowledgeLevelSeries, @Nullable String organizationTypeName,
            List<KnowledgeLevelGroup<T>> children, WorkTypeCategoryDto workTypeCategoryDto, @Nullable CycleDto cycle
    ) {
        this.path = path;
        this.knowledgeLevelSeries = knowledgeLevelSeries;
        this.organizationTypeName = organizationTypeName;
        this.children = children;
        this.workTypeCategoryDto = workTypeCategoryDto;
        this.cycle = cycle;
    }

    public String getOrganizationTypeName() {
        return organizationTypeName != null ? organizationTypeName : "Work Group";
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String getType() {
        return "knowledgeLevelSeriesGroup";
    }

    public KnowledgeLevelSeriesDto getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    public List<KnowledgeLevelGroup<T>> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(KnowledgeTreeNode parent, Integer i) {
        if (parent != null) {
            setPath(parent.getPath() +"/"+ i);
        }
        new ChildPathNormalizer(this);

    }

    @Override
    public int hashCode() {
        return Objects.hash(path,  knowledgeLevelSeries, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeLevelSeriesGroup) obj;
        return Objects.equals(this.path, that.path) &&
                Objects.equals(this.knowledgeLevelSeries, that.knowledgeLevelSeries) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeLevelSeriesGroup[" +
                "id=" + path + ", " +
                "knowledgeLevelSeries=" + knowledgeLevelSeries + ", " +
                "children=" + children + ", " +
                ']';
    }

    public WorkTypeCategoryDto getWorkTypeCategoryDto() {
        return workTypeCategoryDto;
    }

    public CycleDto getCycle() {
        return cycle;
    }
}