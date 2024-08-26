package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class KnowledgeDomainGroup implements DeliveryAllocationBase, NodeWithChildren {
    private final List<KnowledgeDomainDto> knowledgeDomains;
    private final List<DeliveryAllocationList> children;
    private String path;

    public KnowledgeDomainGroup(
            String path,
            List<KnowledgeDomainDto> knowledgeDomains,
            List<DeliveryAllocationList> children
    ) {
        this.path = path;
        this.knowledgeDomains = knowledgeDomains;
        this.children = children;
    }

    public static String createId(List<KnowledgeDomainDto> knowledgeDomainDtos) {
        return knowledgeDomainDtos.stream().map(KnowledgeDomainDto::shortCodeOrName)
                .collect(Collectors.joining(","));
    }

    public void setPath(String path) {
        this.path = path;
        new ChildPathNormalizer(this);
    }

    @Override
    public String getPath() {
        return path;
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
        new ChildPathNormalizer(this);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, knowledgeDomains, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeDomainGroup) obj;
        return Objects.equals(this.path, that.path) &&
                Objects.equals(this.knowledgeDomains, that.knowledgeDomains) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "KnowledgeDomainGroup[" +
                "id=" + path + ", " +
                "knowledgeDomains=" + knowledgeDomains + ", " +
                "children=" + children + ']';
    }

    public String getName() {
        String joinedKdomainNames = knowledgeDomains.stream().map(KnowledgeDomainDto::getName)
                .collect(Collectors.joining(","));
        return joinedKdomainNames + path;
    }
}

