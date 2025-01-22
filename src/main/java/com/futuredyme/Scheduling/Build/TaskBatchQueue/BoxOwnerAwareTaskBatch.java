package com.futuredyme.Scheduling.Build.TaskBatchQueue;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class BoxOwnerAwareTaskBatch implements TaskBatch<WorkProjectFactory, CycleWorkerGrouping> {

    private final TaskBatch<WorkProjectFactory, CycleWorkerGrouping> baseTaskBatch;

    @Getter
    private final NoOverlapDomainBox domainBox;

    @Getter
    private final OrganizationWorkPlanDto organizationWorkPlanDto;

    public BoxOwnerAwareTaskBatch(TaskBatch<WorkProjectFactory, CycleWorkerGrouping> baseTaskBatch, NoOverlapDomainBox domainBox, OrganizationWorkPlanDto organizationWorkPlanDto) {
        this.baseTaskBatch = baseTaskBatch;
        this.domainBox = domainBox;
        this.organizationWorkPlanDto = organizationWorkPlanDto;
    }

    @Override
    public int getBatchSize() {
        return baseTaskBatch.getBatchSize();
    }

    @Override
    public int getTotalTaskBandwidth() {
        return baseTaskBatch.getTotalTaskBandwidth();
    }

    @Override
    public int getMaxTaskBandwidth() {
        return baseTaskBatch.getMaxTaskBandwidth();
    }

    @Override
    public @NotNull Set<Assignment<WorkProjectFactory, CycleWorkerGrouping>> getOutcomes() {
        return baseTaskBatch.getOutcomes();
    }

    @Override
    public void setOutcome(Set<Assignment<WorkProjectFactory, CycleWorkerGrouping>> outcomes) {
        baseTaskBatch.setOutcome(outcomes);
    }

    @Override
    public Set<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> getTasks() {
        return baseTaskBatch.getTasks();
    }

    @Override
    public boolean isInForbiddenListedState() {
        return baseTaskBatch.isInForbiddenListedState();
    }

    @Override
    public void addCurrentStateToForbiddenList() {
        baseTaskBatch.addCurrentStateToForbiddenList();
    }

    @Override
    public int getTaskSize() {
        return baseTaskBatch.getTaskSize();
    }

    @Override
    public int getId() {
        return baseTaskBatch.getId();
    }
}
