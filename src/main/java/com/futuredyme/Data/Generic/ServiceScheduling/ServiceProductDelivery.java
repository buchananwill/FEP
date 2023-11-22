package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class ServiceProductDelivery {

    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne
    private ServiceProduct serviceProduct;
    private LocalDateTime fromTime;
    private LocalDateTime thruTime;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole deliveredTo;

    public UserPartyRole getDeliveredTo() {
        return deliveredTo;
    }

    public void setDeliveredTo(UserPartyRole deliveredTo) {
        this.deliveredTo = deliveredTo;
    }

    public ServiceProductDelivery() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
