package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public interface WorkSchemaNodeTaskSource extends DomainConstrainedTaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, Observer {

    /**
     * Must preserve each distinct instance of a WorkTaskType from this task.
     * */
    List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest);

    void setWorkTaskTypeBandwidthMap(Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkTaskType, Integer>> workTaskTypeBandwidthMap);

    void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap);

    WorkSchemaNode getWorkSchemaNode();

    WorkSchemaNodeFeasibility joinFeasibilityReport(FeasibilityReport feasibilityReport);

    int getTotalExpectedAllocationVolume();

    List<WorkProjectSeriesAssignment> mapToAssignment(BiFunction<WorkProjectSeries, WorkSchemaNode, WorkProjectSeriesAssignment> assignmentMapper);
}
