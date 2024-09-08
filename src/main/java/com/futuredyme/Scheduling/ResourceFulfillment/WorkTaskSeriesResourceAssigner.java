package com.futuredyme.Scheduling.ResourceFulfillment;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItemDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public interface WorkTaskSeriesResourceAssigner {

    @Transactional
    List<WorkTaskSeriesResourceRequirementItemDto> assignFulfillments(Set<WorkTaskSeries> workTaskSeriesCollection);

}
