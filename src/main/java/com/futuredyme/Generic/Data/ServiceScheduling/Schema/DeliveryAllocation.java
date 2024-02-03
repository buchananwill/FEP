package com.futuredyme.Generic.Data.ServiceScheduling.Schema;

import jakarta.persistence.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NamedEntityGraph(
        name = DeliveryAllocation.SPAN_ALLOCATION_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductSeriesSchema", subgraph = "serviceProductSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "deliveryAllocationSize", subgraph = "deliveryAllocationSize.subgraph"),
                @NamedAttributeNode(value = "count")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "deliveryAllocationSize.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "size")
                        }
                )
        }
)

@Entity
@Table(name = "delivery_allocation")
public class DeliveryAllocation {

    public static final String SPAN_ALLOCATION_GRAPH = "deliveryAllocation";
    private static Map<Integer, DeliveryAllocationSize> deliveryAllocationSizeMap = new HashMap<>();
    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    @Basic
    private DeliveryAllocationSize deliveryAllocationSize;
    @Basic
    private Integer count;
    public DeliveryAllocation() {
    }

    public static List<DeliveryAllocation> convertIntegerListToDeliveryAllocations(List<Integer> lessonsTokens) {
        lessonsTokens.stream().distinct().forEach(integer -> deliveryAllocationSizeMap.computeIfAbsent(integer, k -> new DeliveryAllocationSize()).setSize(integer));
        return deliveryAllocationSizeMap.keySet().stream().map(integer -> {
            int sizeCount = (int) lessonsTokens.stream().filter(integer1 -> integer1.equals(integer)).count();
            DeliveryAllocation deliveryAllocation = new DeliveryAllocation();
            deliveryAllocation.setCount(sizeCount);
            deliveryAllocation.setDeliveryAllocationSize(deliveryAllocationSizeMap.get(integer));
            return deliveryAllocation;
        }).filter(deliveryAllocation -> deliveryAllocation.getCount() > 0)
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


    public ServiceProductSeriesSchema getServiceProductCycleSchema() {
        return serviceProductSeriesSchema;
    }

    public void setCourse(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
    }

    public DeliveryAllocationSize getDeliveryAllocationSize() {
        return deliveryAllocationSize;
    }

    public void setDeliveryAllocationSize(DeliveryAllocationSize size) {
        this.deliveryAllocationSize = size;
    }

    @Override
    public String toString() {
        return "{" +
                "size=" + getSize() +
                ", count=" + getCount() +
                '}';
    }

    public Integer getSize() {
        return deliveryAllocationSize.getSize();
    }
}
