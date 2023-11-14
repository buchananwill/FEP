package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NamedEntityGraph(
        name = EntityGraphNames.SPAN_ALLOCATION,
        attributeNodes = {
                @NamedAttributeNode(value = "spanAllocationId"),
                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                @NamedAttributeNode(value = "spanAllocationSize"),
                @NamedAttributeNode(value = "count")
        }
)

@Entity
public class SpanAllocation {

    private static Map<Integer, SpanAllocationSize> spanAllocationSizeMap = new HashMap<>();
    @Id
    @GeneratedValue
    private Long spanAllocationId;
    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceProductCycleSchema serviceProductCycleSchema;
    private SpanAllocationSize spanAllocationSize;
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

    public Long getSpanAllocationId() {
        return spanAllocationId;
    }

    public void setSpanAllocationId(Long spanAllocationId) {
        this.spanAllocationId = spanAllocationId;
    }

    public ServiceProductCycleSchema getCourse() {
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
