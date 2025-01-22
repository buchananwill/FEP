package com.futuredyme.Scheduling.ResourceFulfillment;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Dto.WorkTaskResourceRequirementItemDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public interface WorkTaskSeriesResourceAssigner {

    @Transactional
    List<WorkTaskResourceRequirementItemDto> assignFulfillments(Set<WorkTask> workTaskCollection);

}
