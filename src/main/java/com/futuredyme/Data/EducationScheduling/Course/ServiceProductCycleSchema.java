package com.futuredyme.Data.EducationScheduling.Course;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Entity
public class ServiceProductCycleSchema {


    private String name;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private ServiceProductType serviceProductType;

    public ServiceProductGroup getServiceProductGroup() {
        return serviceProductGroup;
    }

    public void setServiceProductGroup(ServiceProductGroup serviceProductGroup) {
        this.serviceProductGroup = serviceProductGroup;
    }

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_group_id")
    private ServiceProductGroup serviceProductGroup;

    @OneToMany(mappedBy = "serviceProductCycleSchema", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private List<SpanAllocation> spanAllocations;
    private int lessonBandwidth = 1;
    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumPersonsPerCycle;
    @Id
    private UUID serviceProductCycleSchemaId;

    /**
     * Constructor for use by application logic, via Builder.
     */
    public ServiceProductCycleSchema(ServiceProductType serviceProductType) {
        if (serviceProductType == null) {
            throw new IllegalArgumentException("Curriculum must be provided.");
        }
        this.serviceProductType = serviceProductType;
    }

    public ServiceProductCycleSchema() {
    }

    public UUID getServiceProductCycleSchemaId() {
        return serviceProductCycleSchemaId;
    }

    public void setServiceProductCycleSchemaId(UUID uuid) {
        this.serviceProductCycleSchemaId = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String courseDescription) {
        this.name = courseDescription;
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

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public void setServiceProductType(ServiceProductType serviceProductType) {
        this.serviceProductType = serviceProductType;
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

    public int getLessonBandwidth() {
        return this.lessonBandwidth;
    }

    public void setLessonBandwidth(int lessonBandwidth) {
        this.lessonBandwidth = lessonBandwidth;
    }
}
