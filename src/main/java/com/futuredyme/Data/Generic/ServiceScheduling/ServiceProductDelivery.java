package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.Services.ServiceProduct;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class ServiceProductDelivery {

    @Id
    @GeneratedValue
    private Long deliveryId;
    @ManyToOne
    private ServiceProduct serviceProduct;
    private LocalDateTime fromTime;
    private LocalDateTime thruTime;

    public ServiceProductDelivery() {
    }

    public Long getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Long deliveryId) {
        this.deliveryId = deliveryId;
    }

    public ServiceProduct getServiceProduct() {
        return serviceProduct;
    }

    public void setServiceProduct(ServiceProduct serviceProduct) {
        this.serviceProduct = serviceProduct;
    }

    public LocalDateTime getFromTime() {
        return fromTime;
    }

    public void setFromTime(LocalDateTime fromTime) {
        this.fromTime = fromTime;
    }

    public LocalDateTime getThruTime() {
        return thruTime;
    }

    public void setThruTime(LocalDateTime thruTime) {
        this.thruTime = thruTime;
    }

}
