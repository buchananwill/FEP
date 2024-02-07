package com.futuredyme.Data.Generic.CarouselScheduling;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "carousel_option", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"carousel_id", "workProjectSeriesSchema_id"})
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
                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "id")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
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
    @JoinColumn(name = "workProjectSeriesSchema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @OneToMany(mappedBy = "assignedCarouselOption")
    private Set<CarouselOrderItem> subscribers = new HashSet<>();

    public CarouselOption(Carousel carousel, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.carousel = carousel;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.id =  Objects.hash(carousel, workProjectSeriesSchema);
    }

    protected CarouselOption() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(carousel, workProjectSeriesSchema);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOption that)) return false;
        return Objects.equals(carousel, that.getCarousel()) && Objects.equals(workProjectSeriesSchema, that.getServiceProductCycleSchema());
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    public WorkProjectSeriesSchema getServiceProductCycleSchema() {
        return workProjectSeriesSchema;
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
