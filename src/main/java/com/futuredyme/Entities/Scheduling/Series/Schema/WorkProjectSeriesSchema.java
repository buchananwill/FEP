package com.futuredyme.Entities.Scheduling.Series.Schema;


import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.UuidIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.util.*;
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
@NamedEntityGraph(
        name = "ServiceProductCycleSchemaAndServiceProductType",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workTaskType", subgraph = "workTaskType.Subgraph"),
                @NamedAttributeNode(value = "name")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workTaskType.Subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id")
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

    @NaturalId
    @Column(name = "short_code", unique = true, length = 4)
    private String shortCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<DeliveryAllocation> deliveryAllocations = new ArrayList<>();

    @Column(name = "work_project_bandwidth")
    private int workProjectBandwidth = 1;

    @Column(name = "user_to_provider_ratio")
    private float userToProviderRatio = 30;

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    @OneToMany(mappedBy = "workProjectSeriesSchema", fetch = FetchType.LAZY)
    private Collection<CarouselOption> carouselOptions;

    @OneToOne(mappedBy = "workProjectSeriesSchema")
    private Carousel carousel;



    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkSchemaListItem> workSchemaListItems = new LinkedHashSet<>();

    @OneToOne(mappedBy = "workProjectSeriesSchema", orphanRemoval = true)
    private WorkSchemaList workSchemaList;

    protected void setWorkSchemaNodes(Collection<WorkSchemaNode> workSchemaNodes) {
        this.workSchemaNodes = workSchemaNodes;
    }

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Collection<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    public WorkProjectSeriesSchema(UUID id, String name, String shortCode, WorkTaskType workTaskType, int workProjectBandwidth, float userToProviderRatio) {
        this.id = id;
        this.name = name;
        this.shortCode = shortCode;
        this.workTaskType = workTaskType;
        this.workProjectBandwidth = workProjectBandwidth;
        this.userToProviderRatio = userToProviderRatio;
        workTaskType.getWorkProjectSeriesSchemas().add(this);
    }

    public WorkProjectSeriesSchema(String name, String shortCode, WorkTaskType workTaskType, int workProjectBandwidth, float userToProviderRatio) {
        setId(UUID.randomUUID());
        this.name = name;
        this.shortCode = shortCode;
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

    public WorkSchemaList getWorkSchemaList() {
        return workSchemaList;
    }

    public void setWorkSchemaList(WorkSchemaList workSchemaList) {
        this.workSchemaList = workSchemaList;
    }

    public Set<WorkSchemaListItem> getWorkSchemaListItems() {
        return workSchemaListItems;
    }

    public void setWorkSchemaListItems(Set<WorkSchemaListItem> workSchemaListItems) {
        this.workSchemaListItems = workSchemaListItems;
    }

    public List<CarouselGroupOption> getCarouselGroupOptions() {
        return carouselGroupOptions;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema immediate Type, which corresponds to the academic subject in general (e.g. Maths)
     */
    public KnowledgeDomain getKnowledgeDomain() {
        return workTaskType.getKnowledgeDomain();
    }

    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getAllocationEntryTokens() {
        return deliveryAllocations.stream().flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount())).toList();
    }

    public void addDeliveryAllocations(List<Integer> lessonsTokens) {
        List<DeliveryAllocation> deliveryAllocationList = DeliveryAllocation.convertIntegerListToDeliveryAllocations(lessonsTokens);
        deliveryAllocationList.forEach(deliveryAllocation -> deliveryAllocation.setCourse(this));
        this.setDeliveryAllocations(deliveryAllocationList);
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
        schema.setWorkProjectBandwidth(getDefaultSchemaBandwidth());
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

    public void setWorkProjectBandwidth(int projectBandwidth) {
        this.workProjectBandwidth = projectBandwidth;
    }

    public int getDefaultSchemaBandwidth() {
        return this.workProjectBandwidth;
    }

    public List<DeliveryAllocation> getDeliveryAllocations() {
        return deliveryAllocations;
    }

    protected void setDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations.clear();
        this.deliveryAllocations.addAll(deliveryAllocations);
    }

    public float getUserToProviderRatio() {
        return userToProviderRatio;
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

    public void setUserToProviderRatio(float personToTeacherRatio) {
        this.userToProviderRatio = personToTeacherRatio;
    }

    @Override
    public List<DeliveryAllocation> getIntersectionItems() {
        return getDeliveryAllocations();
    }

    public void constructSchemaName() {
        String wttName = getWorkTaskType().getName();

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

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }



    public Collection<WorkSchemaNode> getWorkSchemaNodes() {
        return workSchemaNodes;
    }
}
