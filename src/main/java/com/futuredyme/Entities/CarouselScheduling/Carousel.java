package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationLeaf;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationList;
import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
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
public class Carousel implements Nameable, Identifiable<UUID>, CollectionEntity<Carousel, CarouselOption, WorkProjectSeriesSchema>, SelfSerializing<Carousel, CarouselDto, UUID> {

    public static final String CAMEL_CASE = "carousel";
    public static final String GRAPH_CAROUSEL_WITH_ASSOCIATED_OPTIONS = "graph.carouselWithAssociatedOptions";

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;
    private String name;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "carousel", orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<CarouselOption> carouselOptions = new ArrayList<>();

    /** Carousel Ordinal is one-indexed
     * */
    @Column(name = "carousel_ordinal")
    private Integer carouselOrdinal;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    /**
     *
     * */
    @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_id", unique = true)
    private WorkSchemaNode workSchemaNode;

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    protected Carousel() {
    }


    public Carousel(UUID id, CarouselGroup carouselGroup) {
        this.id = id;
        this.carouselGroup = carouselGroup;
        carouselGroup.getCarousels().add(this);
        workSchemaNode = new WorkSchemaNode(this);
        workSchemaNode.getClosureManager().attachToParent(carouselGroup.getWorkSchemaNode());
    }

    public Carousel(CarouselGroup carouselGroup) {
        this.id = UUID.randomUUID();
        carouselGroup.getCarousels().add(this);
        this.carouselGroup = carouselGroup;
        workSchemaNode = new WorkSchemaNode(this);
        workSchemaNode.getClosureManager().attachToParent(carouselGroup.getWorkSchemaNode());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carousel carousel)) return false;
        return Objects.equals(id, carousel.getId());
    }

    public Set<WorkProjectSeriesSchema> getWorkProjectSeriesSchemas() {
        return carouselOptions.stream().map(CarouselOption::getWorkProjectSeriesSchema).collect(Collectors.toSet());
    }

    public Set<CarouselOrderItem> getSubscribers() {
        return carouselOptions.stream().map(CarouselOption::getAssignedCarouselOrderItems).flatMap(Set::stream).collect(Collectors.toSet());
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public UUID getId() {
        return id;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
        setName(buildName(carouselOrdinal, getCarouselGroup()));
    }

    public void addAll(List<WorkProjectSeriesSchema> list) {
        for (WorkProjectSeriesSchema schema : list) {
            new CarouselOption(this, schema);
        }
    }

    public CarouselOption getOption(WorkTaskType workTaskType) {
        for (CarouselOption carouselOption : carouselOptions) {
            WorkProjectSeriesSchema workProjectSeriesSchema = carouselOption.getWorkProjectSeriesSchema();
            if (workProjectSeriesSchema== null) {
                    System.out.println("about to error");
                    throw new NullPointerException();
            }
            if (workProjectSeriesSchema.getWorkTaskType().equals(workTaskType)) {
                return Optional.of(carouselOption).get();
            }
        }
        return Optional.<CarouselOption>empty().orElseThrow();
    }

    public void copyToCarouselGroup(CarouselGroup carouselGroup) {
        Carousel copiedCarousel = new Carousel();
        copiedCarousel.setCarouselGroup(carouselGroup);
        copiedCarousel.setCarouselOrdinal(this.getCarouselOrdinal());
        copiedCarousel.setName(buildName(carouselOrdinal, carouselGroup));
        this.getCarouselOptions().forEach(carouselOption -> carouselOption.copyToCarousel(copiedCarousel));


    }

    private String buildName(Integer carouselOrdinal, CarouselGroup carouselGroup1) {
        return String.format("%s - %s", carouselGroup1.getName(), carouselOrdinal);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public List<CarouselOption> getCarouselOptions() {
        return carouselOptions;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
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
}
