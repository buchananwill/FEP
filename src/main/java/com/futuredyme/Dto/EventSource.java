package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.EventDto;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;

import java.util.List;
import java.util.Map;

public record EventSource<T>(
        String id,
        T sourceData,
        List<EventDto> events
) {
    public static EventSource<KnowledgeDomainDto> extract(Map.Entry<KnowledgeDomain, List<WorkTask>> knowledgeDomainListEntry) {
        KnowledgeDomainDto knowledgeDomainDto = knowledgeDomainListEntry.getKey().convertToDto();
        List<EventDto> workTaskEventDtos = knowledgeDomainListEntry.getValue().stream()
                .map(EventDto::extract)
                .toList();
        return new EventSource<>(
                knowledgeDomainDto.getId().toString(),
                knowledgeDomainDto,
                workTaskEventDtos
        );
    }


}
