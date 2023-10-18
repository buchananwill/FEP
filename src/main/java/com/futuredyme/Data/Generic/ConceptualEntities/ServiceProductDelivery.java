package com.futuredyme.Data.Generic.ConceptualEntities;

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

}
