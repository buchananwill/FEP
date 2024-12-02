package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.WorkTaskTypeMatrix;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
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

    static @NotNull List<WorkTaskTypeDto> generateWorkTaskTypeCrossProduct(Set<String> workTaskTypeNames, List<KnowledgeDomainDto> finalKDtoList, List<KnowledgeLevelDto> knowledgeLevelDtos) {
        return finalKDtoList.stream()
                .flatMap(knowledgeDomainDto ->
                        knowledgeLevelDtos.stream().flatMap(knowledgeLevelDto ->
                                workTaskTypeNames.stream().map(name ->
                                        new WorkTaskTypeDto(
                                                null, name,
                                                knowledgeDomainDto,
                                                knowledgeLevelDto,
                                                null,
                                                null,
                                                null,
                                                null
                                        )
                                )
                        )).toList();
    }

    public @NotNull List<KnowledgeDomain> getKnowledgeDomainList(WorkTaskTypeMatrix workTaskTypeMatrix) {
        @NotNull List<KnowledgeDomain> knowledgeDomainList = getKnowledgeDomains(workTaskTypeMatrix.getKnowledgeDomainDtoInclusionSet());
        return knowledgeDomainList;
    }

    private @NotNull List<KnowledgeDomain> getKnowledgeDomains(Set<KnowledgeDomainDto> knowledgeDomainDtoSet) {
        return Optional.ofNullable(knowledgeDomainDtoSet).map(domainDtos -> {
            if (!domainDtos.isEmpty()) {
                return knowledgeDomainService.getEntitiesFromDtoExampleList(new ArrayList<>(knowledgeDomainDtoSet));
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

    public  @NotNull List<KnowledgeLevelDto> getKnowledgeLevelDtos(WorkTaskTypeMatrix workTaskTypeMatrix) {
        return workTaskTypeMatrix.getKnowledgeLevelSeriesDtoSet()
                .stream().map(this::getKnowledgeLevels)
                .flatMap(List::stream)
                .map(KnowledgeLevel::convertToDto)
                .toList();
    }

    public List<KnowledgeDomain> getOrCreateKnowledgeDomains(WorkTaskTypeMatrix workTaskTypeMatrix) {
        return workTaskTypeMatrix.getKnowledgeDomainDtoInclusionSet().stream()
                .map(knowledgeDomainService::getOrCreateEntity)
                .toList();
    }

    public List<KnowledgeLevel> getOrCreateKnowledgeLevels(Set<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoSet) {
        return knowledgeLevelSeriesDtoSet.stream()
                .map(this::getOrCreateLevels)
                .flatMap(Collection::stream)
                .toList();

    }

    private List<KnowledgeLevel> getOrCreateLevels(KnowledgeLevelSeriesDto knowledgeLevelSeriesDto) {
        KnowledgeLevelSeries knowledgeLevelSeries = Optional.ofNullable(knowledgeLevelSeriesDto.getId()).map(knowledgeLevelSeriesService::getEntityById).orElse(null);
        List<KnowledgeLevel> responseList;
        if (knowledgeLevelSeries == null) {
            knowledgeLevelSeries = knowledgeLevelSeriesService.getOrCreateEntity(knowledgeLevelSeriesDto);
            responseList = new ArrayList<>(knowledgeLevelSeries.getKnowledgeLevels());
        } else {
            Set<Long> desiredIdSet = knowledgeLevelSeriesDto.getKnowledgeLevels().stream().map(KnowledgeLevelDto::getId).collect(Collectors.toSet());
            if (desiredIdSet.isEmpty()) {
                responseList = new ArrayList<>(knowledgeLevelSeries.getKnowledgeLevels());
            } else {
                responseList = knowledgeLevelSeries.getKnowledgeLevels().stream().filter(kl -> desiredIdSet.contains(kl.getId())).toList();

            }
        }
        return responseList;
    }
}
