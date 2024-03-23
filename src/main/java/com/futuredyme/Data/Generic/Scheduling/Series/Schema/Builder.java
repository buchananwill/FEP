package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;

    public Builder(WorkTaskType serviceType) {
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

    public Builder setWorkProjectBandwidth(int lessonBandwidth) {
        workProjectSeriesSchema.setWorkProjectBandwidth(lessonBandwidth);
        return this;
    }

    public WorkProjectSeriesSchema build() {
        if (this.workProjectSeriesSchema.getWorkTaskType() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.workProjectSeriesSchema.getDeliveryAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }

        String schemaName = constructSchemaName();
        workProjectSeriesSchema.setName(schemaName);

        return this.workProjectSeriesSchema;
    }

    @NotNull
    private String constructSchemaName() {
        String wttName = workProjectSeriesSchema.getWorkTaskType().getName();
        String subjectPart;
        String yearPart;
        if (wttName.contains("Carousel")) {
            int lastIndexOfVia = wttName.lastIndexOf("via");
            subjectPart = wttName.substring(lastIndexOfVia+4);
            yearPart = wttName.substring(0, lastIndexOfVia);
        } else {
            int lastIndexOfColon = wttName.lastIndexOf(":");
            subjectPart = wttName.substring(lastIndexOfColon+2);
            yearPart = wttName.substring(0, lastIndexOfColon);
        }
        return subjectPart + " " + workProjectSeriesSchema.getDeliveryAllocationsPerCycle() + " periods per cycle as: " + workProjectSeriesSchema.getDeliveryAllocations() + ", " + yearPart;
    }


    public WorkTaskType getServiceProductType() {
        return workProjectSeriesSchema.getWorkTaskType();
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return this.workProjectSeriesSchema.getKnowledgeLevel();
    }

}
