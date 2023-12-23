package com.futuredyme.GenericData.CarouselScheduling;

import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * ServiceProductCycleOrderItem
 * */
@NamedEntityGraph(
        name = "ServiceProductCycleOrderItem.Graph",
        attributeNodes = {
                @NamedAttributeNode(value = "carouselOrder", subgraph = "serviceProductCycleOrder.subgraph"),
                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProduceCycleSchema.subgraph"),
                @NamedAttributeNode(value = "preferencePosition"),
                @NamedAttributeNode(value = "active"),
                @NamedAttributeNode(value = "assignedCarouselOption", subgraph = "assignedCarouselOption.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductCycleOrder.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceUser")
                        }
                ),
                @NamedSubgraph(
                        name = "assignedCarouselOption.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProduceCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)

@Entity
@Table(name = "carousel_order_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_carouselorderitem", columnNames = {"carousel_order_id", "service_product_cycle_schema_id"})
})
@NamedQueries({
        @NamedQuery(name = "CarouselOrderItem.findByServiceProductCycleOrder_ServiceUser_Id", query = "select s from CarouselOrderItem s where s.carouselOrder.serviceUser.id in :idSet")
})


public class CarouselOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "carousel_order_id")
    private CarouselOrder carouselOrder;


    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_schema_id")
    private ServiceProductCycleSchema serviceProductCycleSchema;

    /**
     * Preference Position is one-indexed.
     * */
    private int preferencePosition;
    private boolean active;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private CarouselOption assignedCarouselOption;

    public Integer getId() {
        return id;
    }

    protected void setId(Integer id) {
        this.id = id;
    }

    public CarouselOrderItem() {
    }

    public CarouselOrderItem(ServiceProductCycleSchema serviceProductCycleSchema, CarouselOrder carouselOrder) {
        setCourse(serviceProductCycleSchema);
        setServiceProductCycleOrder(carouselOrder);
        carouselOrder.getOrderItems().add(this);
        setActive(true);
    }

    public Carousel getAssignedCarousel() {
        return assignedCarouselOption != null ? assignedCarouselOption.getCarousel() : null;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        this.assignedCarouselOption = assignedCarousel.getOption(serviceProductCycleSchema.getServiceProductType());
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean hasAssignedCarousel() {
        return assignedCarouselOption != null;
    }

    public CarouselOrder getServiceProductCycleOrder() {
        return carouselOrder;
    }

    public void setServiceProductCycleOrder(CarouselOrder carouselOrder) {
        this.carouselOrder = carouselOrder;
    }

    public ServiceProductCycleSchema getserviceProductCycleSchema() {
        return serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public int getPreferencePosition() {
        return preferencePosition;
    }

    public void setPreferencePosition(int sequencePosition) {
        this.preferencePosition = sequencePosition;
    }

    public CarouselOption getCarouselOption() {
        return this.assignedCarouselOption;
    }

    public void setCarouselOption(CarouselOption carouselOption) {
        this.assignedCarouselOption = carouselOption;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOrderItem that)) return false;
        return Objects.equals(carouselOrder, that.getServiceProductCycleOrder()) && Objects.equals(serviceProductCycleSchema, that.getserviceProductCycleSchema());
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselOrder, serviceProductCycleSchema);
    }
}
