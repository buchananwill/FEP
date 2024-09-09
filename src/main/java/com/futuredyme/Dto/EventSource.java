package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.EventDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Map;

public record EventSource<T>(
        String id,
        T sourceData,
        List<EventDto> events
) {
    public static EventSource<KnowledgeDomainDto> extract(Map.Entry<KnowledgeDomain, List<WorkTaskSeries>> knowledgeDomainListEntry) {
        KnowledgeDomainDto knowledgeDomainDto = knowledgeDomainListEntry.getKey().convertToDto();
        List<EventDto> workTaskSeriesEventDtos = knowledgeDomainListEntry.getValue().stream()
                .map(EventDto::extract)
                .toList();
        return new EventSource<>(
                knowledgeDomainDto.getId().toString(),
                knowledgeDomainDto,
                workTaskSeriesEventDtos
        );
    }


}
