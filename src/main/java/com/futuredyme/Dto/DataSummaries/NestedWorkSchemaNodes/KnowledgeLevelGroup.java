package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;

import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelGroup implements DeliveryAllocationBase, NodeWithChildren {
    private final KnowledgeLevelDto knowledgeLevel;
    private final WorkTaskTypeNameDto workTaskTypeName;
    private final CycleDto cycle;
    private final List<Bundle> children;
    private String path;
    public KnowledgeLevelGroup(
            String path,
            KnowledgeLevelDto knowledgeLevel, WorkTaskTypeNameDto workTaskTypeName, CycleDto cycle,
            List<Bundle> children
    ) {
        this.path = path;
        this.knowledgeLevel = knowledgeLevel;
        this.workTaskTypeName = workTaskTypeName;
        this.cycle = cycle;
        this.children = children;
    }

    @Override
    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String getType() {
        return "knowledgeLevelGroup";
    }

    public KnowledgeLevelDto getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public List<Bundle> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(DeliveryAllocationBase parent, Integer i) {
        setPath(parent.getPath() +"/"+ i);
        for (int j = 0; j < children.size(); j++) {
            children.get(j).normalizePaths(this, j);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, knowledgeLevel, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeLevelGroup) obj;
        return Objects.equals(this.path, that.path) &&
                Objects.equals(this.knowledgeLevel, that.knowledgeLevel) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeLevelGroup[" +
                "id=" + path + ", " +
                "knowledgeLevel=" + knowledgeLevel + ", " +
                "children=" + children + ']';
    }

    public WorkTaskTypeNameDto getWorkTaskTypeName() {
        return workTaskTypeName;
    }

    public CycleDto getCycle() {
        return cycle;
    }
}

