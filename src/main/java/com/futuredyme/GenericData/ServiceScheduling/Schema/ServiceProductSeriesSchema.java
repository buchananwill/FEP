package com.futuredyme.GenericData.ServiceScheduling.Schema;


import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = ServiceProductSeriesSchema.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "lessonBandwidth"),
                @NamedAttributeNode(value = "allocationType"),
                @NamedAttributeNode(value = "studentToTeacherRatio"),
                @NamedAttributeNode(value = "maximumPersonsPerCycle"),
                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductType.subgraph"),
                @NamedAttributeNode(value = "deliveryAllocations", subgraph = "subgraph.deliveryAllocations")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.deliveryAllocations",
                        type = DeliveryAllocation.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductSeriesSchema"),
                                @NamedAttributeNode(value = "deliveryAllocationSize"),
                                @NamedAttributeNode(value = "count")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        type = KnowledgeDomain.class,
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
                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductTypeSubgraph"),
                @NamedAttributeNode(value = "name")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductTypeSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)

@Entity
@Table(name = "service_product_series_schema")
@NamedQueries({
        @NamedQuery(name = "ServiceProductCycleSchema.findByIdSet", query = "select s from ServiceProductSeriesSchema s where s.id in :idSet"),
        @NamedQuery(name = "ServiceProductCycleSchema.findByServiceProductType", query = "select s from ServiceProductSeriesSchema s where s.serviceProductType in :serviceProductTypeSet")
})
public class ServiceProductSeriesSchema {


    public static final String GRAPH = "serviceProductSeriesSchema";
    @Id
    private UUID id;
    private String name;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceProductType serviceProductType;
    @OneToMany(mappedBy = "serviceProductSeriesSchema", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private List<DeliveryAllocation> deliveryAllocations = new ArrayList<>();
    private int lessonBandwidth = 1;
    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumPersonsPerCycle;

    /**
     * Constructor for use by application logic, via Builder.
     */
    protected ServiceProductSeriesSchema(ServiceProductType serviceProductType) {
        if (serviceProductType == null) {
            throw new IllegalArgumentException("Service Product Type must be provided.");
        }
        setServiceProductType(serviceProductType);
        setId(UUID.randomUUID());
    }

    /**
     * Constructor for Hibernate
     * */
    protected ServiceProductSeriesSchema() {
    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema immediate Type, which corresponds to the academic subject in general (e.g. Maths)
     */
    public KnowledgeDomain getKnowledgeDomain() {
        return serviceProductType.getKnowledgeDomain();
    }

    public UUID getId() {
        return id;
    }

    protected void setId(UUID uuid) {
        this.id = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<DeliveryAllocation> getDeliveryAllocations() {
        return deliveryAllocations;
    }

    public void setDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations = deliveryAllocations;
    }

    public AllocationType getAllocationType() {
        return allocationType;
    }

    public void setAllocationType(AllocationType allocationType) {
        this.allocationType = allocationType;
    }

    /**
     * Returns the immediate type of the ServiceProductCycleSchema, which corresponds to teaching a specific subject type (e.g. Pure Maths, or Orgnanic Chemistry, distinct from Maths or Chemistry) to a specific year group.
     */
    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    protected void setServiceProductType(ServiceProductType serviceType) {
        this.serviceProductType = serviceType;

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
        if (!(o instanceof ServiceProductSeriesSchema serviceProductSeriesSchema)) return false;
        return Objects.equals(id, serviceProductSeriesSchema.getId());
    }

    @Override
    public String toString() {
        return "Course{" + serviceProductType + ", allocationTokens=" + deliveryAllocations + '}';
    }

    public float getStudentToTeacherRatio() {
        return studentToTeacherRatio;
    }

    public void setStudentToTeacherRatio(float personToTeacherRatio) {
        this.studentToTeacherRatio = personToTeacherRatio;
    }

    public int getMaximumPersonsPerCycle() {
        return maximumPersonsPerCycle;
    }

    public void setMaximumPersonsPerCycle(int maximumPersonsPerCycle) {
        this.maximumPersonsPerCycle = maximumPersonsPerCycle;
    }

    public int getDefaultSchemaBandwidth() {
        return this.lessonBandwidth;
    }

    public void setLessonBandwidth(int lessonBandwidth) {
        this.lessonBandwidth = lessonBandwidth;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return serviceProductType.getKnowledgeLevel();
    }
}
