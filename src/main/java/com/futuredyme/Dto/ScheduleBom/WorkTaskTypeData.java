package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;

public class WorkTaskTypeData {

    private final WorkTaskTypeAreaIndexDto[] workTaskTypeAreaIndexDtos;
    private final WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos;
    private final ResourceClassificationType primaryResourceClassificationType;

    public WorkTaskTypeData(WorkTaskTypeAreaIndexDto[] workTaskTypeAreaIndexDtos, WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        this.workTaskTypeAreaIndexDtos = workTaskTypeAreaIndexDtos;
        this.workProjectSeriesSchemaDtos = workProjectSeriesSchemaDtos;
        this.primaryResourceClassificationType = primaryResourceClassificationType;
    }
}
