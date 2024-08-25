package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class KnowledgeDomainGroup implements DeliveryAllocationBase, NodeWithChildren {
    private final List<KnowledgeDomainDto> knowledgeDomains;
    private final List<DeliveryAllocationList> children;
    private String id;

    public KnowledgeDomainGroup(
            String id,
            List<KnowledgeDomainDto> knowledgeDomains,
            List<DeliveryAllocationList> children
    ) {
        this.id = id;
        this.knowledgeDomains = knowledgeDomains;
        this.children = children;
    }

    public static String createId(List<KnowledgeDomainDto> knowledgeDomainDtos) {
        return knowledgeDomainDtos.stream().map(KnowledgeDomainDto::shortCodeOrName)
                .collect(Collectors.joining(","));
    }

    public void setPath(String path) {
        this.id = path;
        new ChildIdUpdater(this);
    }

    @Override
    public String getPath() {
        return id;
    }

    @Override
    public String getType() {
        return "knowledgeDomainGroup";
    }

    public List<KnowledgeDomainDto> getKnowledgeDomains() {
        return knowledgeDomains;
    }

    public List<DeliveryAllocationList> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(DeliveryAllocationBase parent, Integer i) {
        if (parent != null) {
            setPath(parent.getPath() +"/"+ i);
        }
        for (int j = 0; j < children.size(); j++) {
            DeliveryAllocationList child = children.get(j);
            child.normalizePaths(this, j);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, knowledgeDomains, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeDomainGroup) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.knowledgeDomains, that.knowledgeDomains) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeDomainGroup[" +
                "id=" + id + ", " +
                "knowledgeDomains=" + knowledgeDomains + ", " +
                "children=" + children + ']';
    }

    public String getName() {
        String joinedKdomainNames = knowledgeDomains.stream().map(KnowledgeDomainDto::getName)
                .collect(Collectors.joining(","));
        return joinedKdomainNames + id;
    }
}

