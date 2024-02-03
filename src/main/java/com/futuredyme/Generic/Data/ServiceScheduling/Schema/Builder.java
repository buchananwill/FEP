package com.futuredyme.Generic.Data.ServiceScheduling.Schema;

import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Generic.Data.Services.ServiceProductType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final ServiceProductSeriesSchema serviceProductSeriesSchema;

    public Builder(ServiceProductType serviceType) {
        this.serviceProductSeriesSchema = new ServiceProductSeriesSchema(serviceType);
        this.serviceProductSeriesSchema.setUserToProviderRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.serviceProductSeriesSchema.setId(UUID.randomUUID());
    }

    public Builder setDeliveryAllocation(List<Integer> tokens) {
        this.serviceProductSeriesSchema.addDeliveryAllocations(tokens);
        return this;
    }

    public Builder setUserToProviderRatio(float studentsPerTeacher) {
        serviceProductSeriesSchema.setUserToProviderRatio(studentsPerTeacher);
        return this;
    }

    public Builder setProviderBandwidth(int lessonBandwidth) {
        serviceProductSeriesSchema.setProviderBandwidth(lessonBandwidth);
        return this;
    }

    public ServiceProductSeriesSchema build() {
        if (this.serviceProductSeriesSchema.getServiceProductType() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.serviceProductSeriesSchema.getDeliveryAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }
        if (serviceProductSeriesSchema.getAllocationType() == AllocationType.INDEPENDENT) {
        } else {
        }


        serviceProductSeriesSchema.setName(
                serviceProductSeriesSchema.getServiceProductType().getName() + " " + serviceProductSeriesSchema.getDeliveryAllocationsPerCycle() + " periods per cycle as: " + serviceProductSeriesSchema.getDeliveryAllocations());

        return this.serviceProductSeriesSchema;
    }


    public ServiceProductType getServiceProductType() {
        return serviceProductSeriesSchema.getServiceProductType();
    }

    public Builder setAllocationType(AllocationType allocationType) {
        serviceProductSeriesSchema.setAllocationType(allocationType);
        return this;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return this.serviceProductSeriesSchema.getKnowledgeLevel();
    }

}
