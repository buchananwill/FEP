package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;

import java.time.LocalDateTime;

public class WorkTaskSeriesEventDto {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Long id;
    private final String title;
    private final WorkTaskTypeDto workTaskTypeDto;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public WorkTaskSeriesEventDto(LocalDateTime start, LocalDateTime end, Long id, String title, WorkTaskTypeDto workTaskTypeDto) {
        this.start = start;
        this.end = end;
        this.id = id;
        this.title = title;
        this.workTaskTypeDto = workTaskTypeDto;
    }

    public static WorkTaskSeriesEventDto extract(WorkTaskSeries workTaskSeries) {
        workTaskSeries.mapStartTimeToCycleBeginningThisWeek();
        return new WorkTaskSeriesEventDto(
                workTaskSeries.mapStartTimeToCycleBeginningThisWeek(),
                workTaskSeries.mapEndTimeToCycleBeginningThisWeek(),
                workTaskSeries.getId(),
                workTaskSeries.getWorkTaskType().getNameSpaceIdentifier(),
                workTaskSeries.getWorkTaskType().convertToDto()
        );
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public WorkTaskTypeDto getWorkTaskTypeDto() {
        return workTaskTypeDto;
    }
}
