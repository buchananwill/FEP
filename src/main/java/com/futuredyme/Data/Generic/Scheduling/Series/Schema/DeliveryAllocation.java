package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import com.futuredyme.Data.Generic.Interfaces.ItemEntity;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@NamedEntityGraph(
        name = DeliveryAllocation.SPAN_ALLOCATION_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph"),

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
public class DeliveryAllocation implements ItemEntity<WorkProjectSeriesSchema, UUID, DeliveryAllocation, IntegerScalarProduct> {

    public static final String SPAN_ALLOCATION_GRAPH = "deliveryAllocation";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private WorkProjectSeriesSchema workProjectSeriesSchema;


    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct allocationArea;

    public IntegerScalarProduct getAllocationArea() {
        return allocationArea;
    }

    public void setAllocationArea(IntegerScalarProduct allocationArea) {
        this.allocationArea = allocationArea;
    }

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
        return getAllocationArea().getDimensionX();
    }

    public void setCount(Integer count) {
        getAllocationArea().setDimensionX(count);
    }

    public Long getId() {
        return id;
    }


    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Integer getSize() {
        return getAllocationArea().getDimensionY();
    }

    public void setSize(Integer size) {
        getAllocationArea().setDimensionY(size);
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

    @Override
    public WorkProjectSeriesSchema getFirstType() {
        return getWorkProjectSeriesSchema();
    }

    @Override
    public IntegerScalarProduct getSecondType() {
        return getAllocationArea();
    }
}
