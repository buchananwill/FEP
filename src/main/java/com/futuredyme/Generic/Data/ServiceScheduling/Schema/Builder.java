package com.futuredyme.Generic.Data.ServiceScheduling.Schema;

import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Generic.Data.Services.ServiceProductType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;

    public Builder(ServiceProductType serviceType) {
        this.workProjectSeriesSchema = new WorkProjectSeriesSchema(serviceType);
        this.workProjectSeriesSchema.setUserToProviderRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.workProjectSeriesSchema.setId(UUID.randomUUID());
    }

    public Builder setDeliveryAllocation(List<Integer> tokens) {
        this.workProjectSeriesSchema.addDeliveryAllocations(tokens);
        return this;
    }

    public Builder setUserToProviderRatio(float studentsPerTeacher) {
        workProjectSeriesSchema.setUserToProviderRatio(studentsPerTeacher);
        return this;
    }

    public Builder setProviderBandwidth(int lessonBandwidth) {
        workProjectSeriesSchema.setProviderBandwidth(lessonBandwidth);
        return this;
    }

    public WorkProjectSeriesSchema build() {
        if (this.workProjectSeriesSchema.getServiceProductType() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.workProjectSeriesSchema.getDeliveryAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }
        if (workProjectSeriesSchema.getAllocationType() == AllocationType.INDEPENDENT) {
        } else {
        }


        workProjectSeriesSchema.setName(
                workProjectSeriesSchema.getServiceProductType().getName() + " " + workProjectSeriesSchema.getDeliveryAllocationsPerCycle() + " periods per cycle as: " + workProjectSeriesSchema.getDeliveryAllocations());

        return this.workProjectSeriesSchema;
    }


    public ServiceProductType getServiceProductType() {
        return workProjectSeriesSchema.getServiceProductType();
    }

    public Builder setAllocationType(AllocationType allocationType) {
        workProjectSeriesSchema.setAllocationType(allocationType);
        return this;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return this.workProjectSeriesSchema.getKnowledgeLevel();
    }

}
