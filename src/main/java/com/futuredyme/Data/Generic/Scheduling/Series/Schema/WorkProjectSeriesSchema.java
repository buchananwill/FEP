package com.futuredyme.Data.Generic.Scheduling.Series.Schema;


import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Data.Generic.Interfaces.CollectionEntity;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Interfaces.UuidIdentifiable;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;

import java.util.*;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = WorkProjectSeriesSchema.GRAPH,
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
public class WorkProjectSeriesSchema implements UuidIdentifiable, Nameable, CollectionEntity<WorkProjectSeriesSchema, UUID, DeliveryAllocation, IntegerScalarProduct> {

    public static final String GRAPH = "workProjectSeriesSchema";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_SERVICE_PRODUCT_TYPE = "WorkProjectSeriesSchema.findByWorkTaskType";
    public static final String WORK_PROJECT_SERIES_SCHEMA_FIND_BY_ID_SET = "WorkProjectSeriesSchema.findByIdSet";
    @Id
    private UUID id;
    private String name;

    @NaturalId
    @Column(name = "short_code", unique = true, length = 4)
    private String shortCode;

    /**
     * Default value: can be overridden by individual delivery allocations.
     * */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    // TODO Decide a solution to make it easy to transmit new delivery allocations for a size that was previously "undefined"
    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private List<DeliveryAllocation> deliveryAllocations = new ArrayList<>();

    @Column(name = "work_project_bandwidth")
    private int workProjectBandwidth = 1;
    @Column(name = "user_to_provider_ratio")
    private float userToProviderRatio = 30;

    @OneToMany(mappedBy = "workProjectSeriesSchema", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CarouselGroupOption> carouselGroupOptions = new ArrayList<>();

    public List<CarouselGroupOption> getCarouselGroupOptions() {
        return carouselGroupOptions;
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

    public List<EntryToken<CycleFactory, CycleWorkerGrouping>> getAllocationEntryTokens() {
        return deliveryAllocations.stream().flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<CycleFactory, CycleWorkerGrouping>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount())).toList();
    }

    public void addDeliveryAllocations(List<Integer> lessonsTokens) {
        List<DeliveryAllocation> deliveryAllocationList = DeliveryAllocation.convertIntegerListToDeliveryAllocations(lessonsTokens);
        deliveryAllocationList.forEach(deliveryAllocation -> deliveryAllocation.setCourse(this));
        this.setDeliveryAllocations(deliveryAllocationList);
    }

    public int getDeliveryAllocationsPerCycle() {
        return deliveryAllocations.stream().map(deliveryAllocation -> (deliveryAllocation.getSize() * deliveryAllocation.getCount())).reduce(Integer::sum).orElse(0);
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

    @org.jetbrains.annotations.NotNull
    public void constructSchemaName() {
        String wttName = getWorkTaskType().getName();
        String subjectPart;
        String yearPart;
//        if (wttName.contains("Carousel")) {
//            int lastIndexOfVia = wttName.lastIndexOf("via");
//            subjectPart = wttName.substring(lastIndexOfVia+4);
//            yearPart = wttName.substring(0, lastIndexOfVia);
//        } else {
////            int lastIndexOfColon = wttName.lastIndexOf(":");
////            subjectPart = wttName.substring(lastIndexOfColon+2);
////            yearPart = wttName.substring(0, lastIndexOfColon);
//            subjectPart = wttName;
//            yearPart = "";
//        }
        String constructedName = wttName + " " + getDeliveryAllocationsPerCycle() + " periods per cycle as: " + getDeliveryAllocations();
        setName(constructedName);
    }
}
