package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelSeriesGroup implements DeliveryAllocationBase, NodeWithChildren {

    private final KnowledgeLevelSeriesDto knowledgeLevelSeries;
    @Nullable
    private final String organizationTypeName;
    private final List<KnowledgeLevelGroup> children;
    private String path;
    public KnowledgeLevelSeriesGroup(
            String path,
            KnowledgeLevelSeriesDto knowledgeLevelSeries, @org.jetbrains.annotations.Nullable String organizationTypeName,
            List<KnowledgeLevelGroup> children
    ) {
        this.path = path;
        this.knowledgeLevelSeries = knowledgeLevelSeries;
        this.organizationTypeName = organizationTypeName;
        this.children = children;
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

    public List<KnowledgeLevelGroup> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(DeliveryAllocationBase parent, Integer i) {
        if (parent != null) {
            setPath(parent.getPath() +"/"+ i);
        }
        for (int j = 0; j < children.size(); j++) {
            KnowledgeLevelGroup child = children.get(i);
            child.normalizePaths(this, i);
        }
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

}