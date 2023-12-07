package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final ServiceProductCycleSchema serviceProductCycleSchema;

    public Builder(ServiceProductType serviceType) {
        this.serviceProductCycleSchema = new ServiceProductCycleSchema(serviceType);
        this.serviceProductCycleSchema.setStudentToTeacherRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.serviceProductCycleSchema.setId(UUID.randomUUID());
    }

    public Builder setLessonTokens(List<Integer> tokens) {
        this.serviceProductCycleSchema.addDeliveryAllocations(tokens);
        return this;
    }

    public Builder setTeachersPerStudentBox(float studentsPerTeacher) {
        serviceProductCycleSchema.setStudentToTeacherRatio(studentsPerTeacher);
        return this;
    }

    public void setLessonBandwidth(int lessonBandwidth) {
        serviceProductCycleSchema.setLessonBandwidth(lessonBandwidth);
    }

    public ServiceProductCycleSchema build() {
        if (this.serviceProductCycleSchema.getServiceProductType() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.serviceProductCycleSchema.getDeliveryAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }
        int maxStudentsPerCycle;
        if (serviceProductCycleSchema.getAllocationType() == AllocationType.INDEPENDENT) {
            maxStudentsPerCycle = 300;
        } else {
            maxStudentsPerCycle = 300;
        }
        serviceProductCycleSchema.setMaximumPersonsPerCycle(maxStudentsPerCycle);

        serviceProductCycleSchema.setName(
                serviceProductCycleSchema.getServiceProductType().getName() + " " + serviceProductCycleSchema.getDeliveryAllocationsPerCycle() + " periods per cycle as: " + serviceProductCycleSchema.getDeliveryAllocations());

        return this.serviceProductCycleSchema;
    }


    public ServiceProductType getServiceProductType() {
        return serviceProductCycleSchema.getServiceProductType();
    }

    public Builder setAllocationType(AllocationType allocationType) {
        serviceProductCycleSchema.setAllocationType(allocationType);
        return this;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return this.serviceProductCycleSchema.getKnowledgeLevel();
    }

}
