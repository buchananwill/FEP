package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import jakarta.persistence.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NamedEntityGraph(
        name = SpanAllocation.SPAN_ALLOCATION_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProductCycleSchema.subgraph"),
                @NamedAttributeNode(value = "spanAllocationSize", subgraph = "spanAllocationSize.subgraph"),
                @NamedAttributeNode(value = "count")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "spanAllocationSize.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "size")
                        }
                )
        }
)

@Entity
public class SpanAllocation {

    public static final String SPAN_ALLOCATION_GRAPH = "spanAllocation";
    private static Map<Integer, SpanAllocationSize> spanAllocationSizeMap = new HashMap<>();
    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceProductCycleSchema serviceProductCycleSchema;
    @Basic
    private SpanAllocationSize spanAllocationSize;
    @Basic
    private Integer count;
    public SpanAllocation() {
    }

    public static List<SpanAllocation> convertIntegerListToSpanAllocations(List<Integer> lessonsTokens) {
        lessonsTokens.stream().distinct().forEach(integer -> spanAllocationSizeMap.computeIfAbsent(integer, k -> new SpanAllocationSize()).setSize(integer));
        return spanAllocationSizeMap.keySet().stream().map(integer -> {
            int sizeCount = (int) lessonsTokens.stream().filter(integer1 -> integer1.equals(integer)).count();
            SpanAllocation spanAllocation = new SpanAllocation();
            spanAllocation.setCount(sizeCount);
            spanAllocation.setSpanAllocationSize(spanAllocationSizeMap.get(integer));
            return spanAllocation;
        }).filter(spanAllocation -> spanAllocation.getCount() > 0)
                .toList();
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Integer getId() {
        return id;
    }


    public ServiceProductCycleSchema getServiceProductCycleSchema() {
        return serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public SpanAllocationSize getSpanAllocationSize() {
        return spanAllocationSize;
    }

    public void setSpanAllocationSize(SpanAllocationSize size) {
        this.spanAllocationSize = size;
    }

    @Override
    public String toString() {
        return "{" +
                "size=" + getSize() +
                ", count=" + getCount() +
                '}';
    }

    public Integer getSize() {
        return spanAllocationSize.getSize();
    }
}
