package com.futuredyme.Dto;

import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;

import java.time.LocalDateTime;

public class WorkTaskSeriesEventDto {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Long id;
    private final String title;
    private final Long workTaskTypeId;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public WorkTaskSeriesEventDto(LocalDateTime start, LocalDateTime end, Long id, String title, Long workTaskTypeId) {
        this.start = start;
        this.end = end;
        this.id = id;
        this.title = title;
        this.workTaskTypeId = workTaskTypeId;
    }

    public static WorkTaskSeriesEventDto extract(WorkTaskSeries workTaskSeries) {
        workTaskSeries.mapStartTimeToCycleBeginningThisWeek();
        return new WorkTaskSeriesEventDto(
                workTaskSeries.mapStartTimeToCycleBeginningThisWeek(),
                workTaskSeries.mapEndTimeToCycleBeginningThisWeek(),
                workTaskSeries.getId(),
                workTaskSeries.getWorkTaskType().getNameSpaceIdentifier(),
                workTaskSeries.getWorkTaskType().getId()
        );
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }
}
