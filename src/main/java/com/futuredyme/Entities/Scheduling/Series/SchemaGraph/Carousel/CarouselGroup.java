package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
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

    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeLevel knowledgeLevel;

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "carouselGroup", cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Carousel> carousels = new ArrayList<>();

    @OneToMany(mappedBy = "carouselGroup", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    @OneToMany(mappedBy = "carouselGroup", cascade = {CascadeType.REMOVE}, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselOrder> carouselOrders = new ArrayList<>();

    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @MapsId
    private WorkSchemaNode workSchemaNode;

    /**
     * TODO: revise the WorkSchemaNode architecture, so all entities which effectively extend WSN functionality do this:
     * 1. The WSN is created and saved first.
     * 2. The dependent entity has a MapsId relationship to the WSN, sharing its ID.
     * 3. The dependent entity is created by passing the requisite data to a WSN, which returns the desired dependent.
     * */
    public CarouselGroup(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    /**
     * Hibernate
     * */
    protected CarouselGroup() {
    }



    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    protected void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    public List<CarouselOrder> getCarouselOrders() {
        return carouselOrders;
    }

    protected void setCarouselOrders(List<CarouselOrder> carouselOrders) {
        this.carouselOrders = carouselOrders;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarouselGroup that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<CarouselGroupOption> getIntersectionItems() {
        return getCarouselGroupOptions();
    }

    public List<CarouselGroupOption> getCarouselGroupOptions() {
        return carouselGroupOptions;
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

    public List<Carousel> getCarousels() {
        return carousels;
    }

    public Carousel addCarousel(WorkSchemaNode workSchemaNode) {
        Carousel carousel = new Carousel(this, workSchemaNode);
        carousels.add(carousel);
        carousel.setCarouselOrdinal(carousels.size());
        return carousel;

    }

    public CarouselGroupOption addOption(WorkProjectSeriesSchema workProjectSeriesSchema) {
        CarouselGroupOption carouselGroupOption = new CarouselGroupOption(this, workProjectSeriesSchema);
        carouselGroupOptions.add(carouselGroupOption);
        return carouselGroupOption;
    }


    public CarouselOrder addOrder(UserRole userRole) {
        CarouselOrder carouselOrder = new CarouselOrder(userRole);
        carouselOrders.add(carouselOrder);
        return carouselOrder;
    }
}