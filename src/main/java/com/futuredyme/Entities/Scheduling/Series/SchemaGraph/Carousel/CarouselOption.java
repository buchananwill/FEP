package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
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
    @Column(name = "work_schema_node_id")
    private Long id;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_id", nullable = false)
    private Carousel carousel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @OneToMany(mappedBy = "carouselOption")
    @NotAudited
    private List<CarouselOrderItem> assignedCarouselOptions = new ArrayList<>();

    @Getter
    @OneToOne(orphanRemoval = true, fetch = FetchType.EAGER)
    @MapsId
    private WorkSchemaNode workSchemaNode;

    protected CarouselOption() {
    }

    public CarouselOption(Carousel carousel, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.carousel = carousel;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        workProjectSeriesSchema.getCarouselOptions().add(this);
    }


    public CarouselOption setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
        workSchemaNode.setCarouselOption(this);
        workSchemaNode.getClosureManager().attachToParent(getCarousel().getWorkSchemaNode());
        return this;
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
        return id != null ? id : workSchemaNode.getId();
    }

    @NotNull
    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    @Override
    public void setId(Long idValue) {
        this.id = idValue;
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

    public List<CarouselOrderItem> getAssignedCarouselOrderItems() {
        return assignedCarouselOptions;
    }
}
