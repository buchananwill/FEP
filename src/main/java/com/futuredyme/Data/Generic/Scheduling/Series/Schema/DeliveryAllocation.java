package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.HashSet;
import java.util.List;

@NamedEntityGraph(
        name = DeliveryAllocation.SPAN_ALLOCATION_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "size"),
                @NamedAttributeNode(value = "count")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
        }
)

@Entity
@Table(name = "delivery_allocation")
@Audited
public class DeliveryAllocation {

    public static final String SPAN_ALLOCATION_GRAPH = "deliveryAllocation";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @Basic
    private Integer size;
    @Basic
    private Integer count;
    public DeliveryAllocation() {
    }

    public static List<DeliveryAllocation> convertIntegerListToDeliveryAllocations(List<Integer> lessonsTokens) {
        HashSet<Integer> uniqueIntegers = new HashSet<>(lessonsTokens);
        return uniqueIntegers.stream().map(integer -> {
            int sizeCount = (int) lessonsTokens.stream().filter(integer1 -> integer1.equals(integer)).count();
            DeliveryAllocation deliveryAllocation = new DeliveryAllocation();
            deliveryAllocation.setCount(sizeCount);
            deliveryAllocation.setSize(integer);
            return deliveryAllocation;
        }).toList();
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Long getId() {
        return id;
    }


    public WorkProjectSeriesSchema getServiceProductCycleSchema() {
        return workProjectSeriesSchema;
    }

    public void setCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return "{" +
                "size=" + getSize() +
                ", count=" + getCount() +
                '}';
    }


    public DeliveryAllocation copyTo(WorkProjectSeriesSchema schema) {
        DeliveryAllocation deliveryAllocation = new DeliveryAllocation();
        deliveryAllocation.setCount(getCount());
        deliveryAllocation.setSize(getSize());
        deliveryAllocation.setCourse(schema);
        return deliveryAllocation;
    }
}
