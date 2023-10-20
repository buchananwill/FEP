package com.futuredyme.Data.EducationScheduling.Course;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final ServiceProductCycleSchema serviceProductCycleSchema;

    public Builder(ServiceProductType serviceProductType) {
        this.serviceProductCycleSchema = new ServiceProductCycleSchema(serviceProductType);
        this.serviceProductCycleSchema.setStudentToTeacherRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.serviceProductCycleSchema.setServiceProductCycleSchemaId(UUID.randomUUID());
    }

    public Builder setLessonTokens(List<Integer> tokens) {
        this.serviceProductCycleSchema.addSpanAllocations(tokens);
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
        if (this.serviceProductCycleSchema.getSpanAllocationsPerCycle() < 1) {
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
                serviceProductCycleSchema.getServiceProductType().getName() + " " + serviceProductCycleSchema.getSpanAllocationsPerCycle() + " periods per cycle as: " + serviceProductCycleSchema.getSpanAllocations());

        return this.serviceProductCycleSchema;
    }


    public ServiceProductType getCurriculum() {
        return serviceProductCycleSchema.getServiceProductType();
    }

    public Builder setAllocationType(AllocationType allocationType) {
        serviceProductCycleSchema.setAllocationType(allocationType);
        return this;
    }

    public ServiceProductGroup getServiceProductGroup() {
        return this.serviceProductCycleSchema.getServiceProductGroup();
    }

    public void setServiceProductGroup(ServiceProductGroup serviceProductGroup) {
        this.serviceProductCycleSchema.setServiceProductGroup(serviceProductGroup);
    }
}
