package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkTaskTypeMatrix {

    public void addKnowledgeLevelSeries(Collection<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtos) {
        knowledgeLevelSeriesDtoSet.addAll(knowledgeLevelSeriesDtos);
    }
    public void addKnowledgeDomainInclusions(Collection<KnowledgeDomainDto> knowledgeDomainDtoCollection) {
        knowledgeDomainDtoInclusionSet.addAll(knowledgeDomainDtoCollection);
    }
    public void addKnowledgeDomainExclusions(Collection<KnowledgeDomainDto> knowledgeDomainDtoCollection) {
        knowledgeDomainDtoExclusionSet.addAll(knowledgeDomainDtoCollection);
    }
    public void addWorkTaskTypeNames(Collection<String> workTaskTypeNames) {
        this.workTaskTypeNames.addAll(workTaskTypeNames);
    }

    public Set<KnowledgeLevelSeriesDto> getKnowledgeLevelSeriesDtoSet() {
        return knowledgeLevelSeriesDtoSet;
    }

    public Set<KnowledgeDomainDto> getKnowledgeDomainDtoInclusionSet() {
        return knowledgeDomainDtoInclusionSet;
    }

    public Set<KnowledgeDomainDto> getKnowledgeDomainDtoExclusionSet() {
        return knowledgeDomainDtoExclusionSet;
    }

    public Set<String> getWorkTaskTypeNames() {
        return workTaskTypeNames;
    }

    private final Set<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoSet = new HashSet<>();
    private final Set<KnowledgeDomainDto> knowledgeDomainDtoInclusionSet = new HashSet<>();
    private final Set<KnowledgeDomainDto> knowledgeDomainDtoExclusionSet = new HashSet<>();
    private final Set<String> workTaskTypeNames = new HashSet<>();

    public WorkTaskTypeMatrix(
            List<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoList,
            List<KnowledgeDomainDto> knowledgeDomainDtoInclusions,
            List<KnowledgeDomainDto> knowledgeDomainDtoExclusions,
            List<String> workTaskTypeNameList
    ) {
        addKnowledgeDomainExclusions(knowledgeDomainDtoExclusions);
        addKnowledgeDomainInclusions(knowledgeDomainDtoInclusions);
        addKnowledgeLevelSeries(knowledgeLevelSeriesDtoList);
        addWorkTaskTypeNames(workTaskTypeNameList);
    }
}
