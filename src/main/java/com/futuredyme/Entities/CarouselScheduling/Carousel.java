package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Entity
@Table(name = "carousel")
@NamedQueries({
        @NamedQuery(name = "Carousel.findByIdSetOrderByCarouselOrdinalAsc", query = "select c from Carousel c where c.id in :idSet order by c.carouselOrdinal")
})

@NamedEntityGraph(
        name = "graph.carouselWithAssociatedOptions",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "carouselOrdinal"),
                @NamedAttributeNode(value = "carouselOptions", subgraph = "subgraph.carouselOptions")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOptions",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                        }
                )
        }
)
@Audited
public class Carousel implements Nameable, Identifiable<UUID>, CollectionEntity<Carousel, CarouselOption, WorkProjectSeriesSchema>, SelfSerializing<Carousel, CarouselDto, UUID> {

    public static final String CAMEL_CASE = "carousel";

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;
    private String name;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "carousel", orphanRemoval = true)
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

    public WorkTaskTypeBandwidthToken getBandwidthPerKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        int bandwidthBreakPoint = AcademicConstants.ELECTIVES_TUTOR_GROUP_SIZE;
        List<WorkProjectSeriesSchema> cycleSchemas = carouselOptions.stream().map(CarouselOption::getWorkProjectSeriesSchema).filter(serviceProductSeriesSchema -> serviceProductSeriesSchema.getWorkTaskType().getKnowledgeDomain().equals(knowledgeDomain)).toList();
        int totalBandwidth = 0;
        for (WorkProjectSeriesSchema cycleSchema : cycleSchemas) {
            int subscribersThisCycleSchema = getSubscribersByCourse(cycleSchema).size();
            int localBandwidth = (int) Math.ceil((double) subscribersThisCycleSchema / bandwidthBreakPoint);
            totalBandwidth += localBandwidth;
        }
        return new WorkTaskTypeBandwidthToken(UUID.randomUUID(), totalBandwidth, workProjectSeriesSchema.getWorkTaskType());
    }

    public Set<CarouselOrderItem> getSubscribersByCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return carouselOptions.stream()
                .filter(carouselOption -> carouselOption.getWorkProjectSeriesSchema().equals(workProjectSeriesSchema))
                .flatMap(carouselOption -> carouselOption.getAssignedCarouselOrderItems().stream().filter(CarouselOrderItem::isActive))
                .collect(Collectors.toSet());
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
            WorkProjectSeriesSchema serviceProductCycleSchema = carouselOption.getWorkProjectSeriesSchema();
            if (serviceProductCycleSchema== null) {
                    System.out.println("about to error");
                    throw new NullPointerException();
            }
            if (serviceProductCycleSchema.getWorkTaskType().equals(workTaskType)) {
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
        copiedCarousel.setWorkProjectSeriesSchema(workProjectSeriesSchema.shallowCopy());
        copiedCarousel.getWorkProjectSeriesSchema().setName(String.format("Carousel Schema for %s", copiedCarousel.getName()));
        this.getCarouselOptions().forEach(carouselOption -> carouselOption.copyToCarousel(copiedCarousel));


    }

    private String buildName(Integer carouselOrdinal, CarouselGroup carouselGroup1) {
        return String.format("%s - %s", carouselGroup1.getName(), carouselOrdinal);
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
//        // TODO investigate the various cases for changing the WorkProjectSeriesSchema and how that affects the graph.
//        if (this.workSchemaNode != null) {
//            this.workSchemaNode.getClosureManager().detachFromParents();
//            this.workSchemaNode.setCarousel(null);
//        }
//        this.workSchemaNode = new WorkSchemaNode(workProjectSeriesSchema);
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
                Optional.ofNullable(getWorkProjectSeriesSchema()).map(WorkProjectSeriesSchema::getId).orElse(null),
                Optional.ofNullable(getWorkProjectSeriesSchema()).map(WorkProjectSeriesSchema::getName).orElse(null),
                getCarouselOrdinal(),
                getCarouselGroup().getId(),
                carouselOptions.stream().map(CarouselOption::convertToDto).toList()
        );
    }

    public void computeDeliveryAllocation() {
        WorkProjectSeriesSchema workProjectSeriesSchema = getWorkProjectSeriesSchema();
        if (workProjectSeriesSchema == null) return; // TODO: Require Carousels to have a WPSS?
        // We need:
        // 1. A flat list of every delivery allocation integer list.
        // 2. Order the lists by integer size.
        // 3. While the head of this list is the largest integer size, keep removing units and adding them to the allocation.
        // 4. Every time a unit is transferred, also remove the head of every other queue.
        // 5. When the head of this queue is no longer the largest size, check every other queue for what is now the largest size.
        // 6. Repeats steps 3-5 until all the queues are empty.
        List<List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>>> entryTokenList = carouselOptions.stream()
                .map(CarouselOption::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getAllocationEntryTokens)
                .map(list -> {
                    List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> sortableList = new LinkedList<>(list);
                    sortableList.sort((token1, token2) -> token2.size() - token1.size());
                    return sortableList;
                }).collect(Collectors.toCollection(ArrayList::new));
        int largestToken = 0;
        int maxTokens = 0;
        Map<Integer, IntegerScalarProduct> allocationAreaMap = new HashMap<>();
        Map<Integer, DeliveryAllocation> sizeToDeliveryAllocationMap = workProjectSeriesSchema.getDeliveryAllocations()
                .stream()
                .collect(Collectors.toMap(
                        DeliveryAllocation::getSize,
                        Function.identity()
                ));
        do {
            maxTokens = 0;
            largestToken = 0;
            for (List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens : entryTokenList) {
                if (entryTokens.isEmpty()) continue;
                EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> entryToken = entryTokens.remove(0);
                maxTokens = Math.max(maxTokens, entryTokens.size());
                largestToken = Math.max(largestToken, entryToken.size());
            }
            if (largestToken > 0) {
                Integer sizeForThisToken = largestToken;
                IntegerScalarProduct integerScalarProduct = allocationAreaMap.computeIfAbsent(largestToken, k -> new IntegerScalarProduct(0, sizeForThisToken));
                integerScalarProduct.setDimensionX(integerScalarProduct.getDimensionX()+1);
            }
        } while (maxTokens > 0 && largestToken > 0);
        allocationAreaMap.values().forEach(isp -> {
            DeliveryAllocation deliveryAllocationOrNull = sizeToDeliveryAllocationMap.get(isp.getDimensionY());
            if (deliveryAllocationOrNull!=null) {
                deliveryAllocationOrNull.setAllocationArea(isp);
            } else {
                new DeliveryAllocation(this.workProjectSeriesSchema, isp);
            }
        });
        for (DeliveryAllocation deliveryAllocation : sizeToDeliveryAllocationMap.values()) {
            if (!allocationAreaMap.containsKey(deliveryAllocation.getSize())) {
                deliveryAllocation.setCount(0);
            }
        }
    }
}
