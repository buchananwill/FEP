package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;

import java.util.List;
import java.util.Objects;

public final class KnowledgeLevelGroup implements DeliveryAllocationBase, NodeWithChildren {
    private final KnowledgeLevelDto knowledgeLevel;
    private final WorkTaskTypeNameDto workTaskTypeName;
    private final CycleDto cycleDto;
    private final List<Bundle> children;
    private String id;
    public KnowledgeLevelGroup(
            String id,
            KnowledgeLevelDto knowledgeLevel, WorkTaskTypeNameDto workTaskTypeName, CycleDto cycleDto,
            List<Bundle> children
    ) {
        this.id = id;
        this.knowledgeLevel = knowledgeLevel;
        this.workTaskTypeName = workTaskTypeName;
        this.cycleDto = cycleDto;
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
        return "knowledgeLevelGroup";
    }

    public KnowledgeLevelDto getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public List<Bundle> getChildren() {
        return children;
    }

    @Override
    public void normalizeIds(DeliveryAllocationBase parent, Integer i) {
        setId(parent.getId() +":"+ i);
        for (int j = 0; j < children.size(); j++) {
            children.get(j).normalizeIds(this, j);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, knowledgeLevel, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeLevelGroup) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.knowledgeLevel, that.knowledgeLevel) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeLevelGroup[" +
                "id=" + id + ", " +
                "knowledgeLevel=" + knowledgeLevel + ", " +
                "children=" + children + ']';
    }

    public WorkTaskTypeNameDto getWorkTaskTypeName() {
        return workTaskTypeName;
    }

    public CycleDto getCycleDto() {
        return cycleDto;
    }
}

