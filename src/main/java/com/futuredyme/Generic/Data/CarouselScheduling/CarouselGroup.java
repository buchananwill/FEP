package com.futuredyme.Generic.Data.CarouselScheduling;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@NamedEntityGraph(
        name = CarouselGroup.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name")
        }
)
@Entity
@Table(name = "carousel_group")
public class CarouselGroup {
    public static final String GRAPH = "CarouselGroup.graph";
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "carouselGroup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Carousel> carousels = new LinkedHashSet<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CarouselGroup(UUID uuid) {
        setId(uuid);
    }

    /**
     * Hibernate
     * */
    protected CarouselGroup() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselGroup that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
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