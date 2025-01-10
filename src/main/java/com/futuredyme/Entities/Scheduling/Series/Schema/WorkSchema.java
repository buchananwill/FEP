package com.futuredyme.Entities.Scheduling.Series.Schema;


import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Dto.mapping.WorkSchemaMapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@NamedEntityGraph(
        name = WorkSchema.CAMEL_CASE,
        attributeNodes = {
                @NamedAttributeNode(value = "userToProviderRatio"),
                @NamedAttributeNode(value = "workType", subgraph = "workType.subgraph"),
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
                        name = "workType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workTypeCategory", subgraph = "workType.workTypeCategory"),
                                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                        }
                ),
                @NamedSubgraph(
                        name = "workType.workTypeCategory",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "color")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "color")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        type = KnowledgeLevel.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "levelOrdinal"),
                                @NamedAttributeNode(value = "knowledgeLevelSeries"),
                                @NamedAttributeNode(value = "color")
                        }
                )
        }
)
@Entity
@Table(name = "work_project_series_schema")
@NamedQueries({
        @NamedQuery(name = WorkSchema.WORK_SCHEMA_FIND_BY_ID_SET, query = "select s from WorkSchema s where s.id in :idSet"),
        @NamedQuery(name = WorkSchema.WORK_SCHEMA_FIND_BY_WORK_TYPE, query = "select s from WorkSchema s where s.workType in :workTaskSeriesTypeSet")
})
@Audited
public class WorkSchema implements LongIdentifiable, Nameable, SelfSerializing<WorkSchema, WorkSchemaDto, Long> {

    public static final String CAMEL_CASE = "workSchema";
    public static final String WORK_SCHEMA_FIND_BY_WORK_TYPE = "WorkSchema.findByWorkType";
    public static final String WORK_SCHEMA_FIND_BY_ID_SET = "WorkSchema.findByIdSet";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Setter
    private String name;

    /**
     * -- GETTER --
     *  Returns the immediate type of the ServiceProductCycleSchema, which corresponds to teaching a specific subject type (e.g. Pure Maths, or Orgnanic Chemistry, distinct from Maths or Chemistry) to a specific year group.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_type_id", nullable = false)
    private WorkType workType;

    @OneToMany(mappedBy = "workSchema", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<DeliveryAllocation> deliveryAllocations = new ArrayList<>();

    @Formula("""
            (SELECT dal.allocation_list from delivery_allocation_lists dal where dal.work_project_series_schema_id = id)
            """)
    @NotAudited
    private String deliveryAllocationList = "";


    @Setter
    @Column(name = "user_to_provider_ratio")
    private float userToProviderRatio = 30;

    @OneToMany(mappedBy = "workSchema", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    @OneToMany(mappedBy = "workSchema", fetch = FetchType.LAZY)
    @NotAudited
    private Collection<CarouselOption> carouselOptions = new ArrayList<>();


    @OneToMany(mappedBy = "workSchema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @NotAudited
    private Collection<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    public WorkSchema(String name, WorkType workType, float userToProviderRatio) {

        this.name = name;
        this.workType = workType;
        this.userToProviderRatio = userToProviderRatio;
        workType.getWorkSchemas().add(this);
    }



    public WorkSchema(@NotNull WorkType workType) {
        setWorkType(workType);
        workType.getWorkSchemas().add(this);
    }

    /**
     * Constructor for Hibernate
     * */
    protected WorkSchema() {
    }

    public static @org.jetbrains.annotations.NotNull Predicate<WorkSchema> getDeliveryAllocationSizeAndCountPredicate(WorkSchemaDto workSchemaDto) {
        return wpss ->
                workSchemaDto.deliveryAllocations().values().stream().allMatch(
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

    protected void setDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations.clear();
        this.deliveryAllocations.addAll(deliveryAllocations);
    }

    public String getShortCode() {
        return getWorkType().getShortCode();
    }

    protected void setWorkType(WorkType serviceType) {
        this.workType = serviceType;

    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema immediate Type, which corresponds to the academic subject in general (e.g. Maths)
     */
    public KnowledgeDomain getKnowledgeDomain() {
        return workType.getKnowledgeDomain();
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
        deliveryAllocationList.forEach(deliveryAllocation -> deliveryAllocation.setWorkSchema(this));
        constructSchemaName();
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
        if (!(o instanceof WorkSchema workSchema)) return false;
        return Objects.equals(id, workSchema.getId());
    }


    @Override
    public String toString() {
        return "Course{" + workType + ", allocationTokens=" + deliveryAllocations + '}';
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return workType.getKnowledgeLevel();
    }

    public WorkSchema shallowCopy() {
        WorkSchema schema = new WorkSchema();
        schema.setName(this.getName() + "(Copy)");

        List<DeliveryAllocation> list = deliveryAllocations.stream().map(devAl -> devAl.copyTo(schema)).toList();
        schema.getDeliveryAllocations().addAll(list);
        schema.setUserToProviderRatio(getUserToProviderRatio());
        schema.setWorkType(getWorkType());
        return schema;
    }


    public WorkSchema constructSchemaName() {
        setName(this.toString());
        return this;
    }

    public int getDeliveryAllocationsPerCycle() {
        return deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);
    }

    @Override
    public WorkSchemaDto convertToDto() {
        return MapperProvider.getMapper(WorkSchemaMapper.class).toDto(this);
    }

    public String getSubjectNamePrefix() {
        String wttName = getWorkType().getWorkTypeCategoryName();
        int colonIndex = wttName.indexOf(":");
        return colonIndex > 0 ? wttName.substring(0, colonIndex) : wttName;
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

    public int getProviderRequirementCount() {
        return (int) getWorkType().getResourceRequirementItems().stream().filter(rri -> rri.getProviderRoleType() != null).count();
    }

    public void addDeliveryAllocations(String allocationList) {
        List<Integer> integerList = Arrays.stream(allocationList.split(",")).map(Integer::parseInt).toList();
        addDeliveryAllocations(integerList);
    }

    public List<StaticDeliveryAllocationItemDto> getStaticDeliveryAllocationItemDtos(Long cycleId) {
        return getDeliveryAllocations().stream().map(DeliveryAllocation::getStaticDeliveryAllocations).flatMap(Collection::stream)
                .filter(sda ->sda.getCycle().equals(cycleId))
                .map(StaticDeliveryAllocation::getStaticDeliveryAllocationItems)
                .flatMap(Collection::stream)
                .map(StaticDeliveryAllocationItem::convertToDto)
                .toList();
    }
}
