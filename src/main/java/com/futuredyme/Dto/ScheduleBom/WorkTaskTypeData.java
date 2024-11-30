package com.futuredyme.Dto.ScheduleBom;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;

import java.util.*;

@Getter
public class WorkTaskTypeData {

    private final WorkTaskTypeAreaRankDto[] workTaskTypeAreaRankDtos;
    private final WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos;
    private final Map<Long, WorkProjectSeriesSchemaDto> idToSchemaMap = new HashMap<>();
    private final Map<Long, WorkTaskTypeAreaRankDto> workTaskTypeAreaIndexDtoMap = new HashMap<>();
    private final ResourceClassificationType primaryResourceClassificationType;

    public WorkTaskTypeData(WorkTaskTypeAreaRankDto[] workTaskTypeAreaRankDtos, WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        this.workTaskTypeAreaRankDtos = workTaskTypeAreaRankDtos;
        this.workProjectSeriesSchemaDtos = workProjectSeriesSchemaDtos;
        this.primaryResourceClassificationType = primaryResourceClassificationType;
        validateArrays();
        for (int i = 0; i < workProjectSeriesSchemaDtos.length; i++) {
            WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto = workProjectSeriesSchemaDtos[i];
            idToSchemaMap.put(workProjectSeriesSchemaDto.getId(), workProjectSeriesSchemaDto);
        }
    }

    private void validateArrays() {
        // TODO CHECK INDICES MATCH and ADD TO MAP
    }

    public WorkTaskTypeData(List<WorkTaskTypeAreaRankDto> workTaskTypeAreaRankDtos, List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        List<WorkTaskTypeAreaRankDto> copiedList = new ArrayList<>(workTaskTypeAreaRankDtos);
        copiedList.sort(Comparator.comparing(WorkTaskTypeAreaRankDto::workTaskTypeRank));
        this.workTaskTypeAreaRankDtos = new WorkTaskTypeAreaRankDto[MappingFunctions.getLastInList(copiedList).workTaskTypeRank()];
        for (WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto : workTaskTypeAreaRankDtos) {
            this.workTaskTypeAreaRankDtos[workTaskTypeAreaRankDto.getIndex()] = workTaskTypeAreaRankDto;
            addWttToMap(workTaskTypeAreaRankDto);
        }
        this.workProjectSeriesSchemaDtos = new WorkProjectSeriesSchemaDto[workProjectSeriesSchemaDtos.size()];
        for (int i = 0; i < workProjectSeriesSchemaDtos.size(); i++) {
            this.workProjectSeriesSchemaDtos[i] = workProjectSeriesSchemaDtos.get(i);
        }
        this.primaryResourceClassificationType = primaryResourceClassificationType;
        idToSchemaMap.putAll(MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaDtos));
    }

    private void addWttToMap(WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto) {
        workTaskTypeAreaIndexDtoMap.put(workTaskTypeAreaRankDto.getId(), workTaskTypeAreaRankDto);
    }

    public Integer getWorkTaskTypeZeroIndexFromId(Long id) {
        return workTaskTypeAreaIndexDtoMap.get(id).getIndex();
    }

    @JsonIgnore
    public Collection<Long> getWorkTaskTypeIdCollection() {
        return workTaskTypeAreaIndexDtoMap.keySet();
    }

    public Integer getWorkTaskTypeAssetRoleClassificationZeroIndex(Integer wttIndex) {
        return workTaskTypeAreaRankDtos[wttIndex].getAssetClassificationIndex();
    }
    public Integer getWorkTaskTypeProviderRoleClassificationZeroIndex(Integer wttIndex) {
        return workTaskTypeAreaRankDtos[wttIndex].getProviderClassificationIndex();
    }

}
