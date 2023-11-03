package com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import jakarta.persistence.*;

/**
 * ServiceProductCycleOrderItem
 * */
@Entity
@Table(name = "service_product_cycle_order_items")
@IdClass(ServiceProductCycleOrderItemKey.class)
public class ServiceProductCycleOrderItem {
    @Id
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_order_id")
    private ServiceProductCycleOrder serviceProductCycleOrder;

    @Id
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_cycle_schema_id")
    private ServiceProductCycleSchema serviceProductCycleSchema;

    private int preferencePosition;
    private boolean isActive;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private Carousel assignedCarousel;

    public ServiceProductCycleOrderItem() {
    }

    public ServiceProductCycleOrderItem(ServiceProductCycleSchema serviceProductCycleSchema) {
        setCourse(serviceProductCycleSchema);
        setActive(true);
    }

    public Carousel getAssignedCarousel() {
        return assignedCarousel;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        this.assignedCarousel = assignedCarousel;
        assignedCarousel.getSubscribers().add(this);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public ServiceProductCycleOrder getElectiveRanking() {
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
}
