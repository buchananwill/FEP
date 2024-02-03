package com.futuredyme.Generic.Data.CarouselScheduling;

import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * ServiceProductCycleOrderItem
 * */
@NamedEntityGraph(
        name = CarouselOrderItem.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "carouselOrder", subgraph = "carouselOrder.subgraph"),
                @NamedAttributeNode(value = "serviceProductSeriesSchema", subgraph = "serviceProduceCycleSchema.subgraph"),
                @NamedAttributeNode(value = "preferencePosition"),
                @NamedAttributeNode(value = "active"),
                @NamedAttributeNode(value = "assignedCarouselOption", subgraph = "assignedCarouselOption.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "carouselOrder.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceUser", subgraph = "serviceUser.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceUser.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "assignedCarouselOption.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carousel", subgraph = "carousel.subgraph"),
                                @NamedAttributeNode(value = "serviceProductSeriesSchema"),
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProduceCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "carousel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "carouselGroup", subgraph = "carouselGroup.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "carouselGroup.subgraph",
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
    public static final String GRAPH = "ServiceProductCycleOrderItem.Graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "carousel_order_id")
    private CarouselOrder carouselOrder;


    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_schema_id")
    private ServiceProductSeriesSchema serviceProductSeriesSchema;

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

    public CarouselOrderItem(ServiceProductSeriesSchema serviceProductSeriesSchema, CarouselOrder carouselOrder) {
        setCourse(serviceProductSeriesSchema);
        setServiceProductCycleOrder(carouselOrder);
        carouselOrder.getOrderItems().add(this);
        setActive(true);
    }

    public Carousel getAssignedCarousel() {
        return assignedCarouselOption != null ? assignedCarouselOption.getCarousel() : null;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        this.assignedCarouselOption = assignedCarousel.getOption(serviceProductSeriesSchema.getServiceProductType());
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

    public CarouselOrder getCarouselOrder() {
        return carouselOrder;
    }

    public void setServiceProductCycleOrder(CarouselOrder carouselOrder) {
        this.carouselOrder = carouselOrder;
    }

    public ServiceProductSeriesSchema getserviceProductSeriesSchema() {
        return serviceProductSeriesSchema;
    }

    public void setCourse(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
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
        return Objects.equals(carouselOrder, that.getCarouselOrder()) && Objects.equals(serviceProductSeriesSchema, that.getserviceProductSeriesSchema());
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselOrder, serviceProductSeriesSchema);
    }
}
