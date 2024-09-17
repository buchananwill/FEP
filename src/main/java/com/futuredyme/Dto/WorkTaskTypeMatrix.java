package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;

import java.util.*;

public class WorkTaskTypeMatrix {

    public void addKnowledgeLevelSeries(Collection<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtos) {
        knowledgeLevelSeriesDtoSet.addAll(knowledgeLevelSeriesDtos);
    }
    public void addKnowledgeDomains(Collection<KnowledgeDomainDto> knowledgeDomainDtoCollection) {
        knowledgeDomainDtoInclusionSet.addAll(knowledgeDomainDtoCollection);
    }

    public void addWorkTaskTypeNames(Collection<String> workTaskTypeNames) {
        this.workTaskTypeNames.addAll(workTaskTypeNames);
    }

    public Set<KnowledgeLevelSeriesDto> getKnowledgeLevelSeriesDtoSet() {
        return new HashSet<>(knowledgeLevelSeriesDtoSet);
    }

    public Set<KnowledgeDomainDto> getKnowledgeDomainDtoInclusionSet() {
        return new HashSet<>(knowledgeDomainDtoInclusionSet);
    }

    public Set<String> getWorkTaskTypeNames() {
        return new HashSet<>(workTaskTypeNames);
    }

    private final Set<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoSet = new HashSet<>();
    private final Set<KnowledgeDomainDto> knowledgeDomainDtoInclusionSet = new HashSet<>();
    private final Set<String> workTaskTypeNames = new HashSet<>();

    public WorkTaskTypeMatrix(
            List<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoList,
            List<KnowledgeDomainDto> knowledgeDomainDtoList,
            List<String> workTaskTypeNameList
    ) {
        Optional.ofNullable(knowledgeLevelSeriesDtoList).ifPresent(this::addKnowledgeLevelSeries);
        Optional.ofNullable(knowledgeDomainDtoList).ifPresent(this::addKnowledgeDomains);
        Optional.ofNullable(workTaskTypeNameList).ifPresent(this::addWorkTaskTypeNames);
    }
}
