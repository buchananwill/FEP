package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.List;
import java.util.Map;

public interface WorkSchemaNodeTaskSource extends DomainConstrainedTaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    /**
     * Must preserve each distinct instance of a WorkTaskType from this task.
     * */
    List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest);

    void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap);

}
