package com.futuredyme.Dto.ScheduleBom;

import com.azure.core.annotation.Get;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;

import java.util.*;


public class WorkTaskTypeData {
    @Getter
    private final WorkTaskTypeAreaRankDto[] workTaskTypeAreaRankDtos;
    @Getter
    private final WorkProjectSeriesSchemaDto[] workProjectSeriesSchemaDtos;
    @Getter
    private final Map<Long, WorkProjectSeriesSchemaDto> idToSchemaMap = new HashMap<>();
    @Getter
    private final Map<Long, WorkTaskTypeAreaRankDto> workTaskTypeAreaIndexDtoMap = new HashMap<>();
    @Getter
    private final ResourceClassificationType primaryResourceClassificationType;
    private BitSet[] assetRoleClassificationBitsets = null;
    private BitSet[] providerRoleClassificationBitsets = null;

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
        assetRoleClassificationBitsets = new BitSet[0];
    }

    private void addWttToMap(WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto) {
        workTaskTypeAreaIndexDtoMap.put(workTaskTypeAreaRankDto.getId(), workTaskTypeAreaRankDto);
    }

    public Integer getWorkTaskTypeIndexFromId(Long id) {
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

    public WorkTaskTypeAreaRankDto getWorkTaskTypeAreaRankDto(Long id) {
        return workTaskTypeAreaIndexDtoMap.get(id);
    }

    @JsonIgnore
    public int getArrayLengthForPrimaryResourceClassificationType() {
        return primaryResourceClassificationType.equals(ResourceClassificationType.ASSET) ? getArrayLengthForAssetClassifications() : getArrayLengthForProviderClassifications();
    }

    private int getArrayLengthForProviderClassifications() {
        if (providerRoleClassificationBitsets == null) {
            initializeBitsets();
        }
        return providerRoleClassificationBitsets.length;
    }

    private void initializeBitsets() {
        int providerMaxIndex = Arrays.stream(workTaskTypeAreaRankDtos).mapToInt(WorkTaskTypeAreaRankDto::getProviderClassificationIndex).max().orElse(0);
        int assetMaxIndex = Arrays.stream(workTaskTypeAreaRankDtos).mapToInt(WorkTaskTypeAreaRankDto::getAssetClassificationIndex).max().orElse(0);
        providerRoleClassificationBitsets = new BitSet[providerMaxIndex+1];
        assetRoleClassificationBitsets = new BitSet[assetMaxIndex+1];
        for (int i = 0; i < workTaskTypeAreaRankDtos.length; i++) {
            WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto = workTaskTypeAreaRankDtos[i];
            BitSet providerRoleClassificationBitset = getProviderRoleClassificationBitset(workTaskTypeAreaRankDto.getProviderClassificationIndex());
            BitSet assetRoleClassificationBitset = getAssetRoleClassificationBitset(workTaskTypeAreaRankDto.getAssetClassificationIndex());
            providerRoleClassificationBitset.set(workTaskTypeAreaRankDto.getIndex());
            assetRoleClassificationBitset.set(workTaskTypeAreaRankDto.getIndex());
        }
    }

    private BitSet getProviderRoleClassificationBitset(int providerClassificationIndex) {
        if (providerRoleClassificationBitsets[providerClassificationIndex] == null) {
            providerRoleClassificationBitsets[providerClassificationIndex] = new BitSet(workTaskTypeAreaRankDtos.length);
        }
        return providerRoleClassificationBitsets[providerClassificationIndex];
    }
    private BitSet getAssetRoleClassificationBitset(int assetClassificationIndex) {
        if (assetRoleClassificationBitsets[assetClassificationIndex] == null) {
            assetRoleClassificationBitsets[assetClassificationIndex] = new BitSet(workTaskTypeAreaRankDtos.length);
        }
        return assetRoleClassificationBitsets[assetClassificationIndex];
    }

    private int getArrayLengthForAssetClassifications() {
        if (assetRoleClassificationBitsets == null) {
            initializeBitsets();
        }
        return assetRoleClassificationBitsets.length;
    }
}
