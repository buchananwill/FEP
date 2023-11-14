package com.futuredyme.Data.Generic.ServiceScheduling.Schema;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PRODUCT_CYCLE_SCHEMA,
        attributeNodes = {
                @NamedAttributeNode(value = "serviceProductType"),
                @NamedAttributeNode(value = "lessonBandwidth"),
                @NamedAttributeNode(value = "allocationType"),
                @NamedAttributeNode(value = "studentToTeacherRatio"),
                @NamedAttributeNode(value = "maximumPersonsPerCycle"),
                @NamedAttributeNode(value = "serviceProductCycleSchemaId"),
                @NamedAttributeNode(value = "yearGroupProductCategory"),
                @NamedAttributeNode(value = "spanAllocations", subgraph = "subgraph.spanAllocations")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.spanAllocations",
                        type = SpanAllocation.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "spanAllocationId"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                                @NamedAttributeNode(value = "spanAllocationSize"),
                                @NamedAttributeNode(value = "count")
                        }
                )
        }
)
@Entity
public class ServiceProductCycleSchema {


    private String name;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceProductType serviceProductType;
    @OneToMany(mappedBy = "serviceProductCycleSchema", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private List<SpanAllocation> spanAllocations;
    private int lessonBandwidth = 1;
    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumPersonsPerCycle;
    @Id
    private UUID serviceProductCycleSchemaId;

    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceProductCategory yearGroupProductCategory;

    /**
     * Constructor for use by application logic, via Builder.
     */
    public ServiceProductCycleSchema(ServiceProductType serviceProductType) {
        if (serviceProductType == null) {
            throw new IllegalArgumentException("Curriculum must be provided.");
        }
        setServiceProductType(serviceProductType);

    }

    public ServiceProductCycleSchema() {
    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema Type's parent, which corresponds to the academic year of this course.
     */
    public ServiceProductCategory getYearGroupProductCategory() {
        return this.yearGroupProductCategory;
    }

    /**
     * Returns the Product Category of the ServiceProductCycleSchema immediate Type, which corresponds to the academic subject in general (e.g. Maths)
     */
    public ServiceProductCategory getSubjectProductCategory() {
        return serviceProductType.getProductCategory();
    }

    public UUID getServiceProductCycleSchemaId() {
        return serviceProductCycleSchemaId;
    }

    protected void setServiceProductCycleSchemaId(UUID uuid) {
        this.serviceProductCycleSchemaId = uuid;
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

    public void setServiceProductType(ServiceProductType serviceType) {
        this.serviceProductType = serviceType;
        ServiceProductType parentType = serviceProductType.getParentType();
        if (parentType != null)
            this.yearGroupProductCategory = parentType.getProductCategory();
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
        return Objects.hash(serviceProductCycleSchemaId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleSchema serviceProductCycleSchema)) return false;
        return Objects.equals(serviceProductCycleSchemaId, serviceProductCycleSchema.serviceProductCycleSchemaId);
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
}
