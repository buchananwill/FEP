package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationLeaf;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationList;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.AggregatingEntryTokenManager;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.stream.Collectors;


@Entity
@Table(name = "carousel")
@NamedQueries({
        @NamedQuery(name = "Carousel.findByIdSetOrderByCarouselOrdinalAsc", query = "select c from Carousel c where c.id in :idSet order by c.carouselOrdinal")
})

@NamedEntityGraph(
        name = Carousel.GRAPH_CAROUSEL_WITH_ASSOCIATED_OPTIONS,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "carouselOrdinal"),
                @NamedAttributeNode(value = "carouselOptions", subgraph = "subgraph.carouselOptions")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOptions",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                        }
                )}
)
@Audited
public class Carousel implements Nameable, Identifiable<Long>, CollectionEntity<Carousel, CarouselOption, WorkProjectSeriesSchema, Long>, SelfSerializing<Carousel, CarouselDto, Long> {

    public static final String CAMEL_CASE = "carousel";
    public static final String GRAPH_CAROUSEL_WITH_ASSOCIATED_OPTIONS = "graph.carouselWithAssociatedOptions";

    @Id
    @Column(name = "work_schema_node_id")
    private Long id;

    private String name;

    @Getter
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "carousel", orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<CarouselOption> carouselOptions = new ArrayList<>();

    /** Carousel Ordinal is one-indexed
     * */
    @Getter
    @Column(name = "carousel_ordinal")
    private Integer carouselOrdinal;

    @Getter
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    /**
     *
     * */

    @Getter
    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "work_schema_node_id")
    private WorkSchemaNode workSchemaNode;

    protected Carousel(CarouselGroup carouselGroup, WorkSchemaNode workSchemaNode) {
        this.carouselGroup = carouselGroup;
        setWorkSchemaNode(workSchemaNode);
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
        workSchemaNode.setCarousel(this);
    }

    protected Carousel() {
    }


    public static List<DeliveryAllocationList> getAggregateDeliveryAllocations(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemaList) {
        List<LinkedList<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>>> list = workProjectSeriesSchemaList.stream()
                .map(WorkProjectSeriesSchema::getAllocationEntryTokens)
                .map(LinkedList::new)
                .toList();
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> aggregateList = AggregatingEntryTokenManager.createAggregateList(list);
        Map<Integer, List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>>> collect = aggregateList.stream()
                .collect(Collectors.groupingBy(EntryToken::size));
        return collect.keySet().stream()
                .sorted(Comparator.comparing(Integer::intValue))
                .map(sizeInt -> {
                    List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens = collect.get(sizeInt);
                    List<DeliveryAllocationLeaf> deliveryAllocationLeaves = entryTokens.stream().map(DeliveryAllocation::convertToLeaf)
                            .toList();
                    return DeliveryAllocationList.extract(deliveryAllocationLeaves);
                })
                .toList();

    }

    public static List<KnowledgeDomainDto> getKnowledgeDomainDtoList(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas) {
        return workProjectSeriesSchemas.stream()
                .map(WorkProjectSeriesSchema::getKnowledgeDomain)
                .map(KnowledgeDomain::convertToDto)
                .toList();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carousel carousel)) return false;
        return Objects.equals(getId(), carousel.getId());
    }

    public Long getId() {
        return id != null ? id : workSchemaNode.getId();
    }

    public Set<WorkProjectSeriesSchema> getWorkProjectSeriesSchemas() {
        return carouselOptions.stream().map(CarouselOption::getWorkProjectSeriesSchema).collect(Collectors.toSet());
    }

    public Set<CarouselOrderItem> getSubscribers() {
        return carouselOptions.stream().map(CarouselOption::getAssignedCarouselOrderItems).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    public CarouselOption getOption(WorkTaskType workTaskType) {
        for (CarouselOption carouselOption : carouselOptions) {
            WorkProjectSeriesSchema workProjectSeriesSchema = carouselOption.getWorkProjectSeriesSchema();
            if (workProjectSeriesSchema == null) {
                    System.out.println("about to error");
                    throw new NullPointerException();
            }
            if (workProjectSeriesSchema.getWorkTaskType().equals(workTaskType)) {
                return Optional.of(carouselOption).get();
            }
        }
        return Optional.<CarouselOption>empty().orElseThrow();
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
        setName(buildName(carouselOrdinal, getCarouselGroup()));
    }

    private String buildName(Integer carouselOrdinal, CarouselGroup carouselGroup1) {
        return String.format("%s - %s", carouselGroup1.getName(), carouselOrdinal);
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        if (this.carouselGroup != null) {
            this.carouselGroup.getCarousels().remove(this);
        }
        this.carouselGroup = carouselGroup;
        carouselGroup.getCarousels().add(this);

    }

    @Override
    public List<CarouselOption> getIntersectionItems() {
        return getCarouselOptions();
    }

    public CarouselOption addItem(WorkProjectSeriesSchema workProjectSeriesSchema) {
        CarouselOption carouselOption = new CarouselOption(this, workProjectSeriesSchema);
        carouselOptions.add(carouselOption);
        return carouselOption;
    }

    @Override
    public CarouselDto convertToDto() {
        return new CarouselDto(
                getId(),
                getName(),
                getCarouselOrdinal(),
                getCarouselGroup().getId(),
                carouselOptions.stream().map(CarouselOption::convertToDto).toList()
        );
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }
}
