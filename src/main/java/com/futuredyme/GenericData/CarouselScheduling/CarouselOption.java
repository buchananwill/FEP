package com.futuredyme.GenericData.CarouselScheduling;

import com.futuredyme.GenericData.Interfaces.IntegerIdentifiable;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "carousel_option", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"carousel_id", "serviceProductSeriesSchema_id"})
})
@NamedQueries({
        @NamedQuery(
                name = "CarouselOption.findByIdSet",
                query = "select c from CarouselOption c where c.id in :idSet"
        ),
        @NamedQuery(
                name = CarouselOption.CAROUSEL_OPTION_FIND_BY_CAROUSEL_ID_SET,
                query = "select co from CarouselOption co join Carousel c on c.id = co.carousel.id where c.id in :idSet"
        )
})
@NamedEntityGraph(
        name = CarouselOption.CAROUSEL_OPTION_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "carousel", subgraph = "carousel.subgraph"),
                @NamedAttributeNode(value = "serviceProductSeriesSchema", subgraph = "serviceProductSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "id")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "carousel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
public class CarouselOption implements IntegerIdentifiable {

    public static final String CAROUSEL_OPTION_GRAPH = "CarouselOption.graph";
    public static final String CAROUSEL_OPTION_FIND_BY_CAROUSEL_ID_SET = "CarouselOption.findByCarouselIdSet";
    @Id
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "carousel_id")
    private Carousel carousel;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serviceProductSeriesSchema_id")
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    @OneToMany(mappedBy = "assignedCarouselOption")
    private Set<CarouselOrderItem> subscribers = new HashSet<>();

    public CarouselOption(Carousel carousel, ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.carousel = carousel;
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.id =  Objects.hash(carousel, serviceProductSeriesSchema);
    }

    protected CarouselOption() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(carousel, serviceProductSeriesSchema);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOption that)) return false;
        return Objects.equals(carousel, that.getCarousel()) && Objects.equals(serviceProductSeriesSchema, that.getServiceProductCycleSchema());
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    public ServiceProductSeriesSchema getServiceProductCycleSchema() {
        return serviceProductSeriesSchema;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Set<CarouselOrderItem> getSubscribers() {
        return subscribers;
    }

    public void copyToCarousel(Carousel copiedCarousel) {
        CarouselOption copiedCarouselOption = new CarouselOption(copiedCarousel, this.getServiceProductCycleSchema());
        copiedCarousel.getOptions().add(copiedCarouselOption);
    }
}
