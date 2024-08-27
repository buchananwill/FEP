package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.WorkTaskTypeMatrix;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomainClosure;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class WorkTaskTypeMatrixHandler {

    private final KnowledgeDomainService knowledgeDomainService;
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final KnowledgeLevelService knowledgeLevelService;

    public WorkTaskTypeMatrixHandler(KnowledgeDomainService knowledgeDomainService, KnowledgeLevelSeriesService knowledgeLevelSeriesService, KnowledgeLevelService knowledgeLevelService) {
        this.knowledgeDomainService = knowledgeDomainService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.knowledgeLevelService = knowledgeLevelService;
    }

    public @NotNull List<KnowledgeDomain> getKnowledgeDomainList(WorkTaskTypeMatrix workTaskTypeMatrix) {
        @NotNull List<KnowledgeDomain> dtosFromExampleList = getKnowledgeDomains(workTaskTypeMatrix.getKnowledgeDomainDtoInclusionSet());
        HashSet<Long> excludedIdSet = getExcludedIdSet(workTaskTypeMatrix);
        return removeExcludedDomains(dtosFromExampleList, excludedIdSet);
    }

    private @NotNull HashSet<Long> getExcludedIdSet(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<KnowledgeDomain> excludedKnowledgeDomains = getKnowledgeDomains(workTaskTypeMatrix.getKnowledgeDomainDtoExclusionSet());
        return new HashSet<>(MappingFunctions.getIds(excludedKnowledgeDomains));
    }

    private static @NotNull List<KnowledgeDomain> removeExcludedDomains(@NotNull List<KnowledgeDomain> knowledgeDomains, HashSet<Long> excludedIdSet) {
        return knowledgeDomains.stream()
                .map(KnowledgeDomain::getClosuresAsParent)
                .flatMap(List::stream)
                .map(KnowledgeDomainClosure::getChild)
                .filter(kd -> !excludedIdSet.contains(kd.getId()))
                .toList();
    }

    private @NotNull List<KnowledgeDomain> getKnowledgeDomains(Set<KnowledgeDomainDto> knowledgeDomainDtoExclusionSet) {
        return Optional.ofNullable(knowledgeDomainDtoExclusionSet).map(exclusions -> {
            if (!exclusions.isEmpty()) {
                return knowledgeDomainService.getEntitiesFromDtoExampleList(new ArrayList<>(knowledgeDomainDtoExclusionSet));
            } else {
                return new ArrayList<KnowledgeDomain>();
            }
        }).orElseGet(ArrayList::new);
    }

    public List<KnowledgeLevel> getKnowledgeLevels(KnowledgeLevelSeriesDto knowledgeLevelSeriesDto) {
        if (knowledgeLevelSeriesDto.getKnowledgeLevels().isEmpty()) {
            KnowledgeLevelSeries entityById = knowledgeLevelSeriesService.getEntityById(knowledgeLevelSeriesDto.getId());
            if (entityById == null) {
                entityById = knowledgeLevelSeriesService.getEntitiesFromDtoExampleList(List.of(knowledgeLevelSeriesDto)).stream().findFirst().orElseThrow();
            }
            return new ArrayList<>(entityById.getKnowledgeLevels());
        } else {
            return knowledgeLevelService.getEntitiesFromDtoExampleList(knowledgeLevelSeriesDto.getKnowledgeLevels());
        }
    }

    public List<KnowledgeDomain> getOrCreateKnowledgeDomains(WorkTaskTypeMatrix workTaskTypeMatrix) {
        List<KnowledgeDomain> knowledgeDomainList = workTaskTypeMatrix.getKnowledgeDomainDtoInclusionSet().stream()
                .map(knowledgeDomainService::getOrCreateEntity)
                .toList();
        return removeExcludedDomains(knowledgeDomainList, getExcludedIdSet(workTaskTypeMatrix));
    }

    public List<KnowledgeLevel> getOrCreateKnowledgeLevels(Set<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoSet) {
        return knowledgeLevelSeriesDtoSet.stream()
                .map(knowledgeLevelSeriesService::getOrCreateEntity)
                .map(KnowledgeLevelSeries::getKnowledgeLevels)
                .flatMap(Collection::stream)
                .toList();

    }
}
