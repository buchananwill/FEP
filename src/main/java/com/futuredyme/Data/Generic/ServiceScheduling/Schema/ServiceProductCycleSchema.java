package com.futuredyme.Data.Generic.ServiceScheduling.Schema;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PRODUCT_CYCLE_SCHEMA,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "lessonBandwidth"),
                @NamedAttributeNode(value = "allocationType"),
                @NamedAttributeNode(value = "studentToTeacherRatio"),
                @NamedAttributeNode(value = "maximumPersonsPerCycle"),
                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductType.subgraph"),
                @NamedAttributeNode(value = "spanAllocations", subgraph = "subgraph.spanAllocations")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.spanAllocations",
                        type = SpanAllocation.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                                @NamedAttributeNode(value = "spanAllocationSize"),
                                @NamedAttributeNode(value = "count")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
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
@NamedQueries({
        @NamedQuery(name = "ServiceProductCycleSchema.findByIdSet", query = "select s from ServiceProductCycleSchema s where s.id in :idSet"),
        @NamedQuery(name = "ServiceProductCycleSchema.findByServiceProductType", query = "select s from ServiceProductCycleSchema s where s.serviceProductType in :serviceProductTypeSet")
})
public class ServiceProductCycleSchema {


    @Id
    private UUID id;
    private String name;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceProductType serviceProductType;
    @OneToMany(mappedBy = "serviceProductCycleSchema", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private List<SpanAllocation> spanAllocations = new ArrayList<>();
    private int lessonBandwidth = 1;
    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumPersonsPerCycle;

    /**
     * Constructor for use by application logic, via Builder.
     */
    public ServiceProductCycleSchema(ServiceProductType serviceProductType) {
        if (serviceProductType == null) {
            throw new IllegalArgumentException("Curriculum must be provided.");
        }
        setServiceProductType(serviceProductType);
        setId(UUID.randomUUID());
    }

    public ServiceProductCycleSchema() {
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

    public List<SpanAllocation> getSpanAllocations() {
        return spanAllocations;
    }

    public void setSpanAllocations(List<SpanAllocation> spanAllocations) {
        this.spanAllocations = spanAllocations;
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

    public List<EntryToken<CycleFactory>> getAllocationEntryTokens() {
        return spanAllocations.stream().flatMap(spanAllocation -> Stream.generate(() -> new EntryToken<CycleFactory>(spanAllocation.getSize())).limit(spanAllocation.getCount())).toList();
    }

    public void addSpanAllocations(List<Integer> lessonsTokens) {
        List<SpanAllocation> spanAllocationList = SpanAllocation.convertIntegerListToSpanAllocations(lessonsTokens);
        spanAllocationList.forEach(spanAllocation -> spanAllocation.setCourse(this));
        this.setSpanAllocations(spanAllocationList);
    }

    public int getSpanAllocationsPerCycle() {
        return spanAllocations.stream().map(spanAllocation -> (spanAllocation.getSize() * spanAllocation.getCount())).reduce(Integer::sum).orElse(0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleSchema serviceProductCycleSchema)) return false;
        return Objects.equals(id, serviceProductCycleSchema.getId());
    }

    @Override
    public String toString() {
        return "Course{" + serviceProductType + ", allocationTokens=" + spanAllocations + '}';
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
