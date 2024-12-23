package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.*;

@NamedEntityGraph(
        name = CarouselGroup.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "carouselGroupOptions"),
                @NamedAttributeNode(value = "carousels", subgraph = "carousels.subgraph"),
                @NamedAttributeNode(value = "carouselOrders", subgraph = "carouselOrders.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "carousels.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carouselOptions")
                        }
                ),
                @NamedSubgraph(
                        name = "carouselOrders.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carouselOrderItems")
                        }
                )
        }
)
@Entity
@Table(name = "carousel_group")
@Audited
public class CarouselGroup implements
        CollectionEntity<CarouselGroup, CarouselGroupOption, WorkProjectSeriesSchema, Long>,
        SelfSerializing<CarouselGroup, CarouselGroupDto, Long>,
        Nameable {
    public static final String GRAPH = "CarouselGroup.graph";
    public static final String CAMEL_CASE = "carouselGroup";
    @Id
    @Column(name = "work_schema_node_id")
    private Long id;

    @Setter
    @Getter
    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeLevel knowledgeLevel;

    @Setter
    @Getter
    @Column(name = "name", unique = true)
    private String name;

    @Getter
    @OneToMany(mappedBy = "carouselGroup", cascade = {CascadeType.ALL}, orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private List<Carousel> carousels = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "carouselGroup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "carouselGroup", cascade = {CascadeType.REMOVE}, orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private List<CarouselOrder> carouselOrders = new ArrayList<>();

    @Getter
    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @MapsId
    private WorkSchemaNode workSchemaNode;

    public CarouselGroup(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
        setName(workSchemaNode.getName());
        workSchemaNode.setCarouselGroup(this);
    }

    /**
     * Hibernate
     * */
    protected CarouselGroup() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselGroup that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public Long getId() {
        return id != null ? id : workSchemaNode.getId();
    }

    @Override
    public List<CarouselGroupOption> getIntersectionItems() {
        return getCarouselGroupOptions();
    }

    @Override
    public CarouselGroupDto convertToDto() {
        return CarouselGroupDto.extract(this);
    }

    public List<CarouselOption> getCarouselOptions() {
        return getCarousels().stream()
                .map(Carousel::getCarouselOptions)
                .flatMap(List::stream)
                .toList();
    }

    public Carousel addCarousel(WorkSchemaNode workSchemaNode) {
        Carousel carousel = new Carousel(this, workSchemaNode);
        workSchemaNode.setChildrenAs(ChildrenCollectionType.CAROUSEL);
        carousels.add(carousel);
        carousel.setCarouselOrdinal(carousels.size());
        workSchemaNode.getClosureManager().attachToParent(this.workSchemaNode);
        return carousel;
    }

    @Override
    public CarouselGroupOption addItem(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (knowledgeLevel == null) {
            setKnowledgeLevel(workProjectSeriesSchema.getKnowledgeLevel());
        }
        CarouselGroupOption carouselGroupOption = new CarouselGroupOption(this, workProjectSeriesSchema);
        carouselGroupOptions.add(carouselGroupOption);
        return carouselGroupOption;
    }


    public CarouselOrder addOrder(UserRole userRole) {
        CarouselOrder carouselOrder = new CarouselOrder(userRole);
        carouselOrder.setCarouselGroup(this);
        carouselOrders.add(carouselOrder);
        return carouselOrder;
    }

    public List<WorkProjectSeriesSchema> getOptionSchemas() {
        return carouselGroupOptions.stream().map(CarouselGroupOption::getWorkProjectSeriesSchema).toList();
    }
}