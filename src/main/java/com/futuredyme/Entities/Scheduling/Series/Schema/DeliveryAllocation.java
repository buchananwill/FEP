package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationLeaf;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.DeliveryAllocationTokenManager;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.function.Predicate;

@NamedEntityGraphs(value = {
        @NamedEntityGraph(
                name = DeliveryAllocation.CAMEL_CASE,
                attributeNodes = {
                        @NamedAttributeNode(value = "id"),
                        @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph"),

                },
                subgraphs = {
                        @NamedSubgraph(
                                name = "workProjectSeriesSchema.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id")
                                }
                        ),
                }
        )

})

@Entity
@Table(name = "delivery_allocation")
@Audited
public class DeliveryAllocation implements ItemEntityRead<WorkProjectSeriesSchema, DeliveryAllocation, WorkTaskType>, SelfSerializing<DeliveryAllocation, DeliveryAllocationDto, Long> {

    public static final String CAMEL_CASE = "deliveryAllocation";
    public static final String ALLOCATION_AREA = "allocationArea";

    @Id
    @GeneratedValue
    private Long id;

    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct allocationArea = new IntegerScalarProduct();

    @OneToMany(mappedBy = "deliveryAllocation", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<StaticDeliveryAllocation> staticDeliveryAllocations = new ArrayList<>();

    public static Predicate<DeliveryAllocation> getSizePredicate(Integer size) {
        return deliveryAllocation -> deliveryAllocation.getSize().equals(size);
    }

    public List<StaticDeliveryAllocation> getStaticDeliveryAllocations() {
        return staticDeliveryAllocations;
    }

    public void setStaticDeliveryAllocations(List<StaticDeliveryAllocation> staticDeliveryAllocations) {
        this.staticDeliveryAllocations = staticDeliveryAllocations;
    }

    public DeliveryAllocation() {
    }

    public DeliveryAllocation(WorkProjectSeriesSchema workProjectSeriesSchema, IntegerScalarProduct allocationArea) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.allocationArea = allocationArea;
        workProjectSeriesSchema.getDeliveryAllocations().add(this);
    }

    public DeliveryAllocation(WorkProjectSeriesSchema workProjectSeriesSchema, WorkTaskType workTaskType) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        workProjectSeriesSchema.getDeliveryAllocations().add(this);
    }

    public static List<DeliveryAllocation> convertIntegerListToDeliveryAllocations(List<Integer> lessonsTokens) {
        HashSet<Integer> uniqueIntegers = new HashSet<>(lessonsTokens);
        return uniqueIntegers.stream().map(integer -> {
            int sizeCount = (int) lessonsTokens.stream().filter(integer1 -> integer1.equals(integer)).count();
            DeliveryAllocation deliveryAllocation = new DeliveryAllocation();
            deliveryAllocation.setCount(sizeCount);
            deliveryAllocation.setSize(integer);
            return deliveryAllocation;
        }).toList();
    }

    public IntegerScalarProduct getAllocationArea() {
        return allocationArea;
    }

    public void setAllocationArea(IntegerScalarProduct allocationArea) {
        this.allocationArea = allocationArea;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String toString() {
        return "{" +
                "size=" + getSize() +
                ", count=" + getCount() +
                '}';
    }

    public Integer getSize() {
        return getAllocationArea().getDimensionY();
    }

    public Integer getCount() {
        return getAllocationArea().getDimensionX();
    }

    public void setCount(Integer count) {
        getAllocationArea().setDimensionX(count);
    }

    public void setSize(Integer size) {
        getAllocationArea().setDimensionY(size);
    }

    public DeliveryAllocation copyTo(WorkProjectSeriesSchema schema) {
        DeliveryAllocation deliveryAllocation = new DeliveryAllocation();
        deliveryAllocation.setCount(getCount());
        deliveryAllocation.setSize(getSize());
        deliveryAllocation.setCourse(schema);
        return deliveryAllocation;
    }

    public void setCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    @Override
    public WorkProjectSeriesSchema getEntityA() {
        return getWorkProjectSeriesSchema();
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    @Override
    public WorkTaskType getEntityB() {
        return getWorkTaskType();
    }

    public WorkTaskType getWorkTaskType() {
        return getWorkProjectSeriesSchema().getWorkTaskType();
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
    }


    @Override
    public DeliveryAllocationDto convertToDto() {
        return DeliveryAllocationDto.extract(this);
    }

    public Integer getVolume() {
        return getAllocationArea().getArea() * getWorkProjectSeriesSchema().getWorkProjectBandwidth();
    }

    public StaticDeliveryAllocationItem addStaticAllocation(CycleSubspanGroup cycleSubspanGroup) {
        StaticDeliveryAllocation staticDeliveryAllocation = getStaticDeliveryAllocation(cycleSubspanGroup.getCycle().orElseThrow());
        return staticDeliveryAllocation.addItem(cycleSubspanGroup);
    }

    private StaticDeliveryAllocation getStaticDeliveryAllocation(Cycle parentCycle) {
        Predicate<StaticDeliveryAllocation> cyclePredicate = StaticDeliveryAllocation.getCyclePredicate(parentCycle);
        return new ArrayList<>(getStaticDeliveryAllocations())
                .stream()
                .filter(cyclePredicate)
                .findFirst()
                .orElseGet(() -> new StaticDeliveryAllocation(parentCycle, this));
    }

    private List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> convertToEntryToken() {
        return DeliveryAllocationTokenManager.convertAllocationToEntryToken(this);
    }

    public List<DeliveryAllocationLeaf> convertToAllocationLeafList() {
        return convertToEntryToken()
                .stream().map(DeliveryAllocation::convertToLeaf)
                .toList();
    }

    public static DeliveryAllocationLeaf convertToLeaf(EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> entryToken) {
        return new DeliveryAllocationLeaf(
                UUID.randomUUID().toString(),
                entryToken.size(),
                null
        );
    }

    public static class DtoBuilder {
        private WorkProjectSeriesSchema workProjectSeriesSchema;
        private Integer size = null;
        private Integer count = null;
        private Long id = null;

        public DtoBuilder setSize(Integer size) {
            this.size = size;
            return this;
        }

        public DtoBuilder setCount(Integer count) {
            this.count = count;
            return this;
        }

        public DtoBuilder setId(Long id) {
            this.id = id;
            return this;
        }

        public DtoBuilder setSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
            this.workProjectSeriesSchema = workProjectSeriesSchema;
            return this;
        }

        public DeliveryAllocationDto build() {
            return new DeliveryAllocationDto(
                    this.id,
                    this.size,
                    this.count,
                    this.workProjectSeriesSchema.getId(),
                    Optional.ofNullable(this.workProjectSeriesSchema)
                            .map(WorkProjectSeriesSchema::getWorkTaskType)
                            .map(WorkTaskType::getId)
                            .orElse(null)
            );
        }

    }

}
