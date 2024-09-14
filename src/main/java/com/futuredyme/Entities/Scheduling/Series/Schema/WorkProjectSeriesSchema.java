package com.futuredyme.Entities.Scheduling.Series.Schema;


import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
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
public class WorkProjectSeriesSchema implements LongIdentifiable, Nameable, SelfSerializing<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto, Long> {

    public static final String CAMEL_CASE = "workProjectSeriesSchema";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE = "WorkProjectSeriesSchema.findByWorkTaskType";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_ID_SET = "WorkProjectSeriesSchema.findByIdSet";
    @Id
    @GeneratedValue
    private Long id;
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
    @NotAudited
    private Collection<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    public WorkProjectSeriesSchema(String name, WorkTaskType workTaskType, int workProjectBandwidth, float userToProviderRatio) {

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

    public Optional<DeliveryAllocation> getDeliveryAllocation(Integer size) {
        Predicate<DeliveryAllocation> sizePredicate = DeliveryAllocation.getSizePredicate(size);
        return getDeliveryAllocations()
                .stream()
                .filter(sizePredicate)
                .findFirst();
    }

    public List<DeliveryAllocation> getDeliveryAllocations() {
        return deliveryAllocations;
    }

    protected void setDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations.clear();
        this.deliveryAllocations.addAll(deliveryAllocations);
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
        deliveryAllocationList.forEach(deliveryAllocation -> deliveryAllocation.setWorkProjectSeriesSchema(this));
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

    public StaticDeliveryAllocationItem addStaticDeliveryAllocationItem(CycleSubspanGroup cycleSubspanGroup) {
        DeliveryAllocation deliveryAllocation = getDeliveryAllocation(cycleSubspanGroup.getSize()).orElseThrow();
        return deliveryAllocation.addStaticAllocation(cycleSubspanGroup);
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

    public Long getId() {
        return id;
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

    public DeliveryAllocation addDeliveryAllocation(DeliveryAllocationDto deliveryAllocationDto) {
        DeliveryAllocation deliveryAllocation = new DeliveryAllocation(this, new IntegerScalarProduct(deliveryAllocationDto.count(), deliveryAllocationDto.deliveryAllocationSize()));
        deliveryAllocations.add(deliveryAllocation);
        return deliveryAllocation;
    }

    public Map<Integer, DeliveryAllocation> getDeliveryAllocationsMap() {
        return deliveryAllocations.stream().collect(Collectors.toMap(
                DeliveryAllocation::getSize,
                Function.identity()
        ));
    }

    public DeliveryAllocation removeDeliveryAllocation(@NotNull DeliveryAllocation deliveryAllocation) {
        deliveryAllocations.remove(deliveryAllocation);
        return deliveryAllocation;
    }
}
