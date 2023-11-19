package com.futuredyme.Data.Generic.ServiceScheduling.Order;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import jakarta.persistence.*;

/**
 * ServiceProductCycleOrderItem
 * */
@NamedEntityGraph(
        name = "ServiceProductCycleOrderItem.Graph",
        attributeNodes = {
                @NamedAttributeNode(value = "serviceProductCycleOrder", subgraph = "serviceProductCycleOrder.subgraph"),
                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProduceCycleSchema.subgraph"),
                @NamedAttributeNode(value = "preferencePosition"),
                @NamedAttributeNode(value = "isActive"),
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
@Table(name = "service_product_cycle_order_items")
@NamedQueries({
        @NamedQuery(name = "ServiceProductCycleOrderItem.findByServiceProductCycleOrder_ServiceUser_Id", query = "select s from ServiceProductCycleOrderItem s where s.serviceProductCycleOrder.serviceUser.id in :idSet")
})
@IdClass(ServiceProductCycleOrderItemKey.class)
public class ServiceProductCycleOrderItem {
    @Id
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_order_id")
    private ServiceProductCycleOrder serviceProductCycleOrder;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_schema_id")
    private ServiceProductCycleSchema serviceProductCycleSchema;

    private int preferencePosition;
    private boolean isActive;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private CarouselOption assignedCarouselOption;

    public ServiceProductCycleOrderItem() {
    }

    public ServiceProductCycleOrderItem(ServiceProductCycleSchema serviceProductCycleSchema) {
        setCourse(serviceProductCycleSchema);
        setActive(true);
    }

    public Carousel getAssignedCarousel() {
        return assignedCarouselOption != null ? assignedCarouselOption.getCarousel() : null;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        this.assignedCarouselOption = assignedCarousel.getOption(serviceProductCycleSchema.getServiceProductType());
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean hasAssignedCarousel() {
        return assignedCarouselOption != null;
    }

    public ServiceProductCycleOrder getServiceProductCycleOrder() {
        return serviceProductCycleOrder;
    }

    public void setElectiveRanking(ServiceProductCycleOrder serviceProductCycleOrder) {
        this.serviceProductCycleOrder = serviceProductCycleOrder;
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
}
