package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.Objects;

/**
 * ServiceProductCycleOrderItem
 * */
@NamedEntityGraph(
        name = CarouselOrderItem.CAROUSEL_ORDER_ITEM_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "carouselOrder", subgraph = "carouselOrder.subgraph"),
                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                @NamedAttributeNode(value = "preferencePosition"),
                @NamedAttributeNode(value = "active"),
                @NamedAttributeNode(value = "carouselOption", subgraph = "carouselOption.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "carouselOrder.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "userRole")
                        }
                ),
                @NamedSubgraph(
                        name = "carouselOption.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carousel", subgraph = "carousel.subgraph"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                                @NamedAttributeNode(value = "workSchemaNode")
                        }
                ),

                @NamedSubgraph(
                        name = "carousel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carouselGroup")
                        }
                )
        }
)

@Entity
@Table(name = "carousel_order_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_carouselorderitem", columnNames = {"carousel_order_id", "work_project_series_schema_id"})
})
@NamedQueries({
        @NamedQuery(name = "CarouselOrderItem.findByServiceProductCycleOrder_ServiceUser_Id", query = "select s from CarouselOrderItem s where s.carouselOrder.userRole.id in :idSet")
})

@Audited
public class CarouselOrderItem implements ItemEntityRead<CarouselOrder, CarouselOrderItem, WorkProjectSeriesSchema>, SelfSerializing<CarouselOrderItem, CarouselOrderItemDto, Long>, IdSettable<Long> {
    public static final String CAROUSEL_ORDER_ITEM_GRAPH = "CarouselOrderItem.Graph";
    public static final String ENTITY_A = CarouselOrder.CAMEL_CASE;
    public static final String ENTITY_B = WorkProjectSeriesSchema.CAMEL_CASE;
    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Hash-basis: treat as immutable
     * */
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_order_id")
    private CarouselOrder carouselOrder;


    /**
     * Hash-basis: treat as immutable
     * */
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    /**
     * Preference Position is one-indexed.
     * */
    @Setter
    @Getter
    @Column(name = "preference_position")
    private Integer preferencePosition;
    @Setter
    private Boolean active;

    @Getter
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_carousel_option_id")
    private CarouselOption carouselOption;

    protected CarouselOrderItem() {
    }

    public CarouselOrderItem(CarouselOrder carouselOrder, WorkProjectSeriesSchema workProjectSeriesSchema) {
        setCourse(workProjectSeriesSchema);
        setCarouselOrder(carouselOrder);
        setActive(true);
    }

    protected void setCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Carousel getAssignedCarousel() {
        return carouselOption != null ? carouselOption.getCarousel() : null;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        setCarouselOption(assignedCarousel.getOption(workProjectSeriesSchema.getWorkTaskType()));
    }

    public Boolean isActive() {
        return active;
    }

    public boolean hasAssignedCarousel() {
        return carouselOption != null;
    }

    public void setCarouselOption(CarouselOption carouselOption) {
        if (this.carouselOption != null) {
            carouselOption.getAssignedCarouselOrderItems().remove(this);
        }
        this.carouselOption = carouselOption;
        if (carouselOption != null) carouselOption.getAssignedCarouselOrderItems().add(this);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselOrder, workProjectSeriesSchema);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselOrderItem that)) return false;
        if (this.getId() != null && that.getId() != null) return getId().equals(that.getId());
        return Objects.equals(carouselOrder, that.getCarouselOrder()) && Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema());
    }

    protected void setCarouselOrder(CarouselOrder carouselOrder) {
        this.carouselOrder = carouselOrder;
    }

    @Override
    public CarouselOrder getEntityA() {
        return getCarouselOrder();
    }

    @Override
    public WorkProjectSeriesSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    @Override
    public CarouselOrderItemDto convertToDto() {
        return CarouselOrderItemDto.extract(this);
    }
}
