package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;

import java.util.*;

public class WorkTaskTypeData {

    private final WorkTaskTypeAreaIndexDto[] workTaskTypeAreaIndexDtos;
    private final WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos;
    private final Map<Long, WorkProjectSeriesSchemaDto> idToSchemaMap = new HashMap<>();
    private final Map<Long, WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtoMap = new HashMap<>();
    private final ResourceClassificationType primaryResourceClassificationType;

    public WorkTaskTypeData(WorkTaskTypeAreaIndexDto[] workTaskTypeAreaIndexDtos, WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        this.workTaskTypeAreaIndexDtos = workTaskTypeAreaIndexDtos;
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

    public WorkTaskTypeData(List<WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtos, List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        List<WorkTaskTypeAreaIndexDto> copiedList = new ArrayList<>(workTaskTypeAreaIndexDtos);
        copiedList.sort(Comparator.comparing(WorkTaskTypeAreaIndexDto::workTaskTypeIndex));
        this.workTaskTypeAreaIndexDtos = new WorkTaskTypeAreaIndexDto[copiedList.get(copiedList.size()-1).getZeroIndexed()+1];
        for (WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto : workTaskTypeAreaIndexDtos) {
            this.workTaskTypeAreaIndexDtos[workTaskTypeAreaIndexDto.getZeroIndexed()] = workTaskTypeAreaIndexDto;
            addWttToMap(workTaskTypeAreaIndexDto);
        }
        this.workProjectSeriesSchemaDtos = new WorkProjectSeriesSchemaDto[workProjectSeriesSchemaDtos.size()];
        for (int i = 0; i < workProjectSeriesSchemaDtos.size(); i++) {
            this.workProjectSeriesSchemaDtos[i] = workProjectSeriesSchemaDtos.get(i);
        }
        this.primaryResourceClassificationType = primaryResourceClassificationType;
        idToSchemaMap.putAll(MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaDtos));
    }

    private void addWttToMap(WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto) {
        workTaskTypeAreaIndexDtoMap.put(workTaskTypeAreaIndexDto.getId(), workTaskTypeAreaIndexDto);
    }

    public Integer getWorkTaskTypeZeroIndexFromId(Long id) {
        return workTaskTypeAreaIndexDtoMap.get(id).getZeroIndexed();
    }

    public Collection<Long> getWorkTaskTypeIdCollection() {
        return workTaskTypeAreaIndexDtoMap.keySet();
    }

    public Integer getWorkTaskTypeAssetRoleClassificationZeroIndex(Integer wttIndex) {
        return workTaskTypeAreaIndexDtos[wttIndex].getAssetClassificationZeroIndex();
    }
    public Integer getWorkTaskTypeProviderRoleClassificationZeroIndex(Integer wttIndex) {
        return workTaskTypeAreaIndexDtos[wttIndex].getProviderClassificationZeroIndex();
    }

    public int getWorkTaskTypeArrayLength() {
        return workTaskTypeAreaIndexDtos.length;
    }
}
