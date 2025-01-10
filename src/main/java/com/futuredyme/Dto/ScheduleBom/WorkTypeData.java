package com.futuredyme.Dto.ScheduleBom;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;

import java.util.*;


public class WorkTypeData {
    @Getter
    private final WorkTypeAreaRankDto[] workTypeAreaRankDtos;
    @Getter
    private final WorkSchemaDto[] workSchemaDtos;
    @Getter
    private final Map<Long, WorkSchemaDto> idToSchemaMap = new HashMap<>();
    @Getter
    private final Map<Long, WorkTypeAreaRankDto> workTypeAreaIndexDtoMap = new HashMap<>();
    @Getter
    private final ResourceClassificationType primaryResourceClassificationType;
    private BitSet[] assetRoleClassificationBitsets = null;
    private BitSet[] providerRoleClassificationBitsets = null;

    public WorkTypeData(List<WorkTypeAreaRankDto> workTypeAreaRankDtos, List<WorkSchemaDto> workSchemaDtos, ResourceClassificationType primaryResourceClassificationType) {
        List<WorkTypeAreaRankDto> copiedList = new ArrayList<>(workTypeAreaRankDtos);
        copiedList.sort(Comparator.comparing(WorkTypeAreaRankDto::workTypeRank));
        this.workTypeAreaRankDtos = new WorkTypeAreaRankDto[MappingFunctions.getLastInList(copiedList).workTypeRank()];
        for (WorkTypeAreaRankDto workTypeAreaRankDto : workTypeAreaRankDtos) {
            this.workTypeAreaRankDtos[workTypeAreaRankDto.getIndex()] = workTypeAreaRankDto;
            addWttToMap(workTypeAreaRankDto);
        }
        this.workSchemaDtos = new WorkSchemaDto[workSchemaDtos.size()];
        for (int i = 0; i < workSchemaDtos.size(); i++) {
            this.workSchemaDtos[i] = workSchemaDtos.get(i);
        }
        this.primaryResourceClassificationType = primaryResourceClassificationType;
        idToSchemaMap.putAll(MappingFunctions.mapIdsToEntities(workSchemaDtos));
        assetRoleClassificationBitsets = new BitSet[0];
    }

    private void addWttToMap(WorkTypeAreaRankDto workTypeAreaRankDto) {
        workTypeAreaIndexDtoMap.put(workTypeAreaRankDto.getId(), workTypeAreaRankDto);
    }

    public Integer getWorkTypeIndexFromId(Long id) {
        return workTypeAreaIndexDtoMap.get(id).getIndex();
    }

    @JsonIgnore
    public Collection<Long> getWorkTypeIdCollection() {
        return workTypeAreaIndexDtoMap.keySet();
    }

    public Integer getWorkTypeAssetRoleClassificationZeroIndex(Integer wttIndex) {
        return workTypeAreaRankDtos[wttIndex].getAssetClassificationIndex();
    }
    public Integer getWorkTypeProviderRoleClassificationZeroIndex(Integer wttIndex) {
        return workTypeAreaRankDtos[wttIndex].getProviderClassificationIndex();
    }

    public WorkTypeAreaRankDto getWorkTypeAreaRankDto(Long id) {
        WorkTypeAreaRankDto workTypeAreaRankDto = workTypeAreaIndexDtoMap.get(id);
        if (workTypeAreaRankDto == null) {
            throw new IllegalArgumentException(String.format("WorkType id not found: %s", id));
        }
        return workTypeAreaRankDto;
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
        int providerMaxIndex = Arrays.stream(workTypeAreaRankDtos).mapToInt(WorkTypeAreaRankDto::getProviderClassificationIndex).max().orElse(0);
        int assetMaxIndex = Arrays.stream(workTypeAreaRankDtos).mapToInt(WorkTypeAreaRankDto::getAssetClassificationIndex).max().orElse(0);
        providerRoleClassificationBitsets = new BitSet[providerMaxIndex+1];
        assetRoleClassificationBitsets = new BitSet[assetMaxIndex+1];
        for (int i = 0; i < workTypeAreaRankDtos.length; i++) {
            WorkTypeAreaRankDto workTypeAreaRankDto = workTypeAreaRankDtos[i];
            BitSet providerRoleClassificationBitset = getProviderRoleClassificationBitset(workTypeAreaRankDto.getProviderClassificationIndex());
            BitSet assetRoleClassificationBitset = getAssetRoleClassificationBitset(workTypeAreaRankDto.getAssetClassificationIndex());
            providerRoleClassificationBitset.set(workTypeAreaRankDto.getIndex());
            assetRoleClassificationBitset.set(workTypeAreaRankDto.getIndex());
        }
    }

    private BitSet getProviderRoleClassificationBitset(int providerClassificationIndex) {
        if (providerRoleClassificationBitsets[providerClassificationIndex] == null) {
            providerRoleClassificationBitsets[providerClassificationIndex] = new BitSet(workTypeAreaRankDtos.length);
        }
        return providerRoleClassificationBitsets[providerClassificationIndex];
    }
    private BitSet getAssetRoleClassificationBitset(int assetClassificationIndex) {
        if (assetRoleClassificationBitsets[assetClassificationIndex] == null) {
            assetRoleClassificationBitsets[assetClassificationIndex] = new BitSet(workTypeAreaRankDtos.length);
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
