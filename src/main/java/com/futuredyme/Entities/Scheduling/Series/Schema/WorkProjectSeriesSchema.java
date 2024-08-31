package com.futuredyme.Entities.Scheduling.Series.Schema;


import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.UuidIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = WorkProjectSeriesSchema.CAMEL_CASE,
        attributeNodes = {
                @NamedAttributeNode(value = "workProjectBandwidth"),
                @NamedAttributeNode(value = "userToProviderRatio"),
                @NamedAttributeNode(value = "workTaskType", subgraph = "workTaskType.subgraph"),
                @NamedAttributeNode(value = "deliveryAllocations", subgraph = "subgraph.deliveryAllocations")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.deliveryAllocations",
                        attributeNodes = {
                                @NamedAttributeNode(value = "allocationArea")
                        }
                ),
                @NamedSubgraph(
                        name = "workTaskType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                )

        }
)
@Entity
@Table(name = "work_project_series_schema")
@NamedQueries({
        @NamedQuery(name = WorkProjectSeriesSchema.WORK_PROJECT_SERIES_SCHEMA_FIND_BY_ID_SET, query = "select s from WorkProjectSeriesSchema s where s.id in :idSet"),
        @NamedQuery(name = WorkProjectSeriesSchema.WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE, query = "select s from WorkProjectSeriesSchema s where s.workTaskType in :workTaskSeriesTypeSet")
})
@Audited
public class WorkProjectSeriesSchema implements UuidIdentifiable, Nameable, CollectionEntity<WorkProjectSeriesSchema, DeliveryAllocation, WorkTaskType>, SelfSerializing<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, UUID> {

    public static final String CAMEL_CASE = "workProjectSeriesSchema";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE = "WorkProjectSeriesSchema.findByWorkTaskType";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_ID_SET = "WorkProjectSeriesSchema.findByIdSet";
    @Id
    private UUID id;
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<DeliveryAllocation> deliveryAllocations = new ArrayList<>();

    @Column(name = "work_project_bandwidth")
    private int workProjectBandwidth = 1;

    @Column(name = "user_to_provider_ratio")
    private float userToProviderRatio = 30;

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    @OneToMany(mappedBy = "workProjectSeriesSchema", fetch = FetchType.LAZY)
    private Collection<CarouselOption> carouselOptions;


    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Collection<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    public WorkProjectSeriesSchema(UUID id, String name, WorkTaskType workTaskType, int workProjectBandwidth, float userToProviderRatio) {
        this.id = id;
        this.name = name;
        this.workTaskType = workTaskType;
        this.workProjectBandwidth = workProjectBandwidth;
        this.userToProviderRatio = userToProviderRatio;
        workTaskType.getWorkProjectSeriesSchemas().add(this);
    }

    public WorkProjectSeriesSchema(String name, WorkTaskType workTaskType, int workProjectBandwidth, float userToProviderRatio) {
        setId(UUID.randomUUID());
        this.name = name;
        this.workTaskType = workTaskType;
        this.workProjectBandwidth = workProjectBandwidth;
        this.userToProviderRatio = userToProviderRatio;
        workTaskType.getWorkProjectSeriesSchemas().add(this);
    }

    /**
     * Constructor for use by application logic, via Builder.
     */
    public WorkProjectSeriesSchema(@NotNull WorkTaskType workTaskType) {
        setId(UUID.randomUUID());
        setWorkTaskType(workTaskType);
        workTaskType.getWorkProjectSeriesSchemas().add(this);
    }

    /**
     * Constructor for Hibernate
     * */
    protected WorkProjectSeriesSchema() {
    }

    public static @org.jetbrains.annotations.NotNull Predicate<WorkProjectSeriesSchema> getDeliveryAllocationSizeAndCountPredicate(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {
        return wpss ->
                workProjectSeriesSchemaDto.deliveryAllocations().values().stream().allMatch(
                        deliveryAllocationDto ->
                                wpss.getDeliveryAllocation(deliveryAllocationDto.deliveryAllocationSize())
                                .map(deliveryAllocation -> deliveryAllocation.getCount().equals(deliveryAllocationDto.count()))
                                        .orElse(false)
                );
    }

    public List<CarouselGroupOption> getCarouselGroupOptions() {
        return carouselGroupOptions;
    }

    public String getShortCode() {
        return getWorkTaskType().getShortCode();
    }

    /**
     * Returns the immediate type of the ServiceProductCycleSchema, which corresponds to teaching a specific subject type (e.g. Pure Maths, or Orgnanic Chemistry, distinct from Maths or Chemistry) to a specific year group.
     */
    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    protected void setWorkTaskType(WorkTaskType serviceType) {
        this.workTaskType = serviceType;

    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema immediate Type, which corresponds to the academic subject in general (e.g. Maths)
     */
    public KnowledgeDomain getKnowledgeDomain() {
        return workTaskType.getKnowledgeDomain();
    }

    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getAllocationEntryTokens() {
        return deliveryAllocations
                .stream()
                .sorted(Comparator.comparing(DeliveryAllocation::getSize))
                .flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount()))
                .toList();
    }

    public void addDeliveryAllocations(List<Integer> lessonsTokens) {
        List<DeliveryAllocation> deliveryAllocationList = DeliveryAllocation.convertIntegerListToDeliveryAllocations(lessonsTokens);
        deliveryAllocationList.forEach(deliveryAllocation -> deliveryAllocation.setCourse(this));
        this.setDeliveryAllocations(deliveryAllocationList);
    }

    public List<CycleSubspanGroup> getStaticDeliveryAllocations(Cycle cycle) {
        Predicate<StaticDeliveryAllocation> staticDeliveryAllocationPredicate = StaticDeliveryAllocation.getCyclePredicate(cycle);
        return getDeliveryAllocations().stream()
                .map(DeliveryAllocation::getStaticDeliveryAllocations)
                .flatMap(List::stream)
                .filter(staticDeliveryAllocationPredicate)
                .map(StaticDeliveryAllocation::getCycleSubspanGroups)
                .flatMap(List::stream)
                .toList();
    }

    public List<DeliveryAllocation> getDeliveryAllocations() {
        return deliveryAllocations;
    }

    protected void setDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations.clear();
        this.deliveryAllocations.addAll(deliveryAllocations);
    }

    public StaticDeliveryAllocationItem addStaticDeliveryAllocationItem(CycleSubspanGroup cycleSubspanGroup) {
        DeliveryAllocation deliveryAllocation = getDeliveryAllocation(cycleSubspanGroup.getSize()).orElseThrow();
        return deliveryAllocation.addStaticAllocation(cycleSubspanGroup);
    }

    public Optional<DeliveryAllocation> getDeliveryAllocation(Integer size) {
        Predicate<DeliveryAllocation> sizePredicate = DeliveryAllocation.getSizePredicate(size);
        return getDeliveryAllocations()
                .stream()
                .filter(sizePredicate)
                .findFirst();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesSchema workProjectSeriesSchema)) return false;
        return Objects.equals(id, workProjectSeriesSchema.getId());
    }

    public UUID getId() {
        return id;
    }

    protected void setId(UUID uuid) {
        this.id = uuid;
    }

    @Override
    public String toString() {
        return "Course{" + workTaskType + ", allocationTokens=" + deliveryAllocations + '}';
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return workTaskType.getKnowledgeLevel();
    }

    public WorkProjectSeriesSchema shallowCopy() {
        WorkProjectSeriesSchema schema = new WorkProjectSeriesSchema();
        schema.setName(this.getName() + "(Copy)");
        schema.setWorkProjectBandwidth(getWorkProjectBandwidth());
        schema.setId(UUID.randomUUID());
        List<DeliveryAllocation> list = deliveryAllocations.stream().map(devAl -> devAl.copyTo(schema)).toList();
        schema.getDeliveryAllocations().addAll(list);
        schema.setUserToProviderRatio(getUserToProviderRatio());
        schema.setWorkTaskType(getWorkTaskType());
        return schema;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWorkProjectBandwidth() {
        return this.workProjectBandwidth;
    }

    public void setWorkProjectBandwidth(int projectBandwidth) {
        this.workProjectBandwidth = projectBandwidth;
    }

    public float getUserToProviderRatio() {
        return userToProviderRatio;
    }

    public void setUserToProviderRatio(float personToTeacherRatio) {
        this.userToProviderRatio = personToTeacherRatio;
    }

    @Override
    public List<DeliveryAllocation> getIntersectionItems() {
        return getDeliveryAllocations();
    }

    public void constructSchemaName() {
        String wttName = getWorkTaskType().getNameSpaceIdentifier();

        String constructedName = wttName + " " + getDeliveryAllocationsPerCycle() + " periods per cycle as: " + getDeliveryAllocations();
        setName(constructedName);
    }

    public int getDeliveryAllocationsPerCycle() {
        return deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);
    }

    @Override
    public WorkProjectSeriesSchemaDto convertToDto() {
        return WorkProjectSeriesSchemaDto.extract(this);
    }

    public Collection<CarouselOption> getCarouselOptions() {
        return carouselOptions;
    }

    public void setCarouselOptions(Collection<CarouselOption> carouselOptions) {
        this.carouselOptions = carouselOptions;
    }

    public String getSubjectNamePrefix() {
        String wttName = getWorkTaskType().getName();
        int colonIndex = wttName.indexOf(":");
        return colonIndex > 0 ? wttName.substring(0, colonIndex) : wttName;
    }

    public Collection<WorkSchemaNode> getWorkSchemaNodes() {
        return workSchemaNodes;
    }

    protected void setWorkSchemaNodes(Collection<WorkSchemaNode> workSchemaNodes) {
        this.workSchemaNodes = workSchemaNodes;
    }
}
