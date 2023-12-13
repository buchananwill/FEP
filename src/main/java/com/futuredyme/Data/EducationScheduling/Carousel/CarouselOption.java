package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "carousel_option", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"carousel_id", "serviceProductCycleSchema_id"})
})
@NamedQueries({
        @NamedQuery(name = "CarouselOption.findByIdSet", query = "select c from CarouselOption c where c.id in :idSet")
})
@NamedEntityGraph(
        name = "CarouselOption.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "carousel"),
                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                @NamedAttributeNode(value = "id")
        }
)
public class CarouselOption implements IntegerIdentifiable {

    @Id
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_id")
    private Carousel carousel;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serviceProductCycleSchema_id")
    private ServiceProductCycleSchema serviceProductCycleSchema;
    @OneToMany(mappedBy = "assignedCarouselOption")
    private Set<ServiceProductCycleOrderItem> subscribers = new HashSet<>();

    public CarouselOption(Carousel carousel, ServiceProductCycleSchema serviceProductCycleSchema) {
        this.carousel = carousel;
        this.serviceProductCycleSchema = serviceProductCycleSchema;
        this.id =  Objects.hash(carousel, serviceProductCycleSchema);
    }

    protected CarouselOption() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(carousel, serviceProductCycleSchema);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOption that)) return false;
        return Objects.equals(carousel, that.getCarousel()) && Objects.equals(serviceProductCycleSchema, that.getServiceProductCycleSchema());
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    public ServiceProductCycleSchema getServiceProductCycleSchema() {
        return serviceProductCycleSchema;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Set<ServiceProductCycleOrderItem> getSubscribers() {
        return subscribers;
    }
}
