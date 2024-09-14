package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.*;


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
@Audited
@Entity
@Table(name = "carousel_option", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"carousel_id", "work_project_series_schema_id"})
})
public class CarouselOption implements LongIdentifiable, SelfSerializing<CarouselOption, CarouselOptionDto, Long>, ItemEntityRead<Carousel, CarouselOption, WorkProjectSeriesSchema>, IdSettable<Long> {


    public static final String CAROUSEL_OPTION_GRAPH = "CarouselOption.graph";
    public static final String CAROUSEL_OPTION_FIND_BY_CAROUSEL_ID_SET = "CarouselOption.findByCarouselIdSet";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_id", nullable = false)
    private Carousel carousel;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @OneToMany(mappedBy = "assignedCarouselOption")
    private Set<CarouselOrderItem> assignedCarouselOptions = new HashSet<>();

    @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_id", unique = true)
    private WorkSchemaNode workSchemaNode;

    public CarouselOption(Carousel carousel, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.carousel = carousel;
        this.workProjectSeriesSchema = workProjectSeriesSchema;

        carousel.getCarouselOptions().add(this);
        workProjectSeriesSchema.getCarouselOptions().add(this);

        workSchemaNode = new WorkSchemaNode(this);
        workSchemaNode.getClosureManager().attachToParent(carousel.getWorkSchemaNode());
        workSchemaNode.setWorkProjectSeriesSchema(workProjectSeriesSchema);
    }

    protected CarouselOption() {
    }

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    @Override
    public int hashCode() {
        return Objects.hash(carousel, workProjectSeriesSchema, id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOption that)) return false;
        if (getId() != null && that.getId() != null) return getId().equals(that.getId());
        return Objects.equals(carousel, that.getCarousel()) && Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema());
    }

    @Override
    public Long getId() {
        return id;
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    @NotNull
    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    @Override
    public void setId(Long idValue) {
        this.id = idValue;
    }

    public void copyToCarousel(Carousel copiedCarousel) {
        new CarouselOption(copiedCarousel, this.getWorkProjectSeriesSchema());
    }

    @Override
    public CarouselOptionDto convertToDto() {
        return new CarouselOptionDto(getId(), getCarousel().getId(), getWorkProjectSeriesSchema().getId());
    }

    @Override
    public Carousel getEntityA() {
        return getCarousel();
    }

    @Override
    public WorkProjectSeriesSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    public void prepareToRemove() {
        List<CarouselOrderItem> assignedCarouselOrderItems = new ArrayList<>(this.getAssignedCarouselOrderItems());
        for (CarouselOrderItem coi : assignedCarouselOrderItems) {
            coi.setCarouselOption(null);
        }
        getCarousel().getCarouselOptions().remove(this);
        getWorkProjectSeriesSchema().getCarouselOptions().remove(this);
    }

    public Set<CarouselOrderItem> getAssignedCarouselOrderItems() {
        return assignedCarouselOptions;
    }
}
