package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Map;

public record EventSource<T>(
        String id,
        T sourceData,
        List<WorkTaskSeriesEventDto> events
) {
    public static EventSource<KnowledgeDomainDto> extract(Map.Entry<KnowledgeDomain, List<WorkTaskSeries>> knowledgeDomainListEntry) {
        KnowledgeDomainDto knowledgeDomainDto = knowledgeDomainListEntry.getKey().convertToDto();
        List<WorkTaskSeriesEventDto> workTaskSeriesEventDtos = knowledgeDomainListEntry.getValue().stream()
                .map(WorkTaskSeriesEventDto::extract)
                .toList();
        return new EventSource<>(
                knowledgeDomainDto.getId().toString(),
                knowledgeDomainDto,
                workTaskSeriesEventDtos
        );
    }
}
