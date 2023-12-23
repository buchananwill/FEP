package com.futuredyme.GenericData.CarouselScheduling;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "carousel_group")
public class CarouselGroup {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToMany(mappedBy = "carouselGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Carousel> carousels = new LinkedHashSet<>();

    public CarouselGroup(UUID uuid) {
        setId(uuid);
    }

    /**
     * Hibernate
     * */
    protected CarouselGroup() {
    }

    public Set<Carousel> getCarousels() {
        return carousels;
    }

    public void setCarousels(Set<Carousel> carousels) {
        this.carousels = carousels;
    }


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

}