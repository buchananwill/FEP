package com.futuredyme.GenericData.ServiceScheduling.Schema;

import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final ServiceProductSeriesSchema serviceProductSeriesSchema;

    public Builder(ServiceProductType serviceType) {
        this.serviceProductSeriesSchema = new ServiceProductSeriesSchema(serviceType);
        this.serviceProductSeriesSchema.setStudentToTeacherRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.serviceProductSeriesSchema.setId(UUID.randomUUID());
    }

    public Builder setLessonTokens(List<Integer> tokens) {
        this.serviceProductSeriesSchema.addDeliveryAllocations(tokens);
        return this;
    }

    public Builder setTeachersPerStudentBox(float studentsPerTeacher) {
        serviceProductSeriesSchema.setStudentToTeacherRatio(studentsPerTeacher);
        return this;
    }

    public Builder setLessonBandwidth(int lessonBandwidth) {
        serviceProductSeriesSchema.setLessonBandwidth(lessonBandwidth);
        return this;
    }

    public ServiceProductSeriesSchema build() {
        if (this.serviceProductSeriesSchema.getServiceProductType() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.serviceProductSeriesSchema.getDeliveryAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }
        int maxStudentsPerCycle;
        if (serviceProductSeriesSchema.getAllocationType() == AllocationType.INDEPENDENT) {
            maxStudentsPerCycle = 300;
        } else {
            maxStudentsPerCycle = 300;
        }
        serviceProductSeriesSchema.setMaximumPersonsPerCycle(maxStudentsPerCycle);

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
