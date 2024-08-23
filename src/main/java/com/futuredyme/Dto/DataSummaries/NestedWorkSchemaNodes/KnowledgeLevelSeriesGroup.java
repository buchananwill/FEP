package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelSeriesGroup implements DeliveryAllocationBase, NodeWithChildren {

    private final KnowledgeLevelSeriesDto knowledgeLevelSeries;


    public String getOrganizationTypeName() {
        return organizationTypeName != null ? organizationTypeName : "Work Group";
    }

    @Nullable
    private final String organizationTypeName;
    private final List<KnowledgeLevelGroup> children;
    private String id;
    public KnowledgeLevelSeriesGroup(
            String id,
            KnowledgeLevelSeriesDto knowledgeLevelSeries, @org.jetbrains.annotations.Nullable String organizationTypeName,
            List<KnowledgeLevelGroup> children
    ) {
        this.id = id;
        this.knowledgeLevelSeries = knowledgeLevelSeries;
        this.organizationTypeName = organizationTypeName;
        this.children = children;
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

    public KnowledgeLevelSeriesDto getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    public List<KnowledgeLevelGroup> getChildren() {
        return children;
    }

    @Override
    public void normalizeIds(DeliveryAllocationBase parent, Integer i) {
        if (parent != null) {
            setId(parent.getId() +":"+ i);
        }
        for (int j = 0; j < children.size(); j++) {
            KnowledgeLevelGroup child = children.get(i);
            child.normalizeIds(this, i);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(id,  knowledgeLevelSeries, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeLevelSeriesGroup) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.knowledgeLevelSeries, that.knowledgeLevelSeries) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeLevelSeriesGroup[" +
                "id=" + id + ", " +
                "knowledgeLevelSeries=" + knowledgeLevelSeries + ", " +
                "children=" + children + ", " +
                ']';
    }

}