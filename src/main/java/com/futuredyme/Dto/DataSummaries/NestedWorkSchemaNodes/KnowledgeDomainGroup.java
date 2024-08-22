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

    public KnowledgeDomainGroup(List<KnowledgeDomainDto> knowledgeDomainDtos, List<DeliveryAllocationList> list) {
        this.knowledgeDomains = knowledgeDomainDtos;
        this.children = list;
        createId(knowledgeDomainDtos);
    }

    public static String createId(List<KnowledgeDomainDto> knowledgeDomainDtos) {
        String created = knowledgeDomainDtos.stream().map(KnowledgeDomainDto::shortCodeOrName)
                .collect(Collectors.joining(","));
        return created;
    }

    public void setId(String id) {
        this.id = id;
        new ChildIdUpdater(this);
    }

    @Override
    public String getId() {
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

