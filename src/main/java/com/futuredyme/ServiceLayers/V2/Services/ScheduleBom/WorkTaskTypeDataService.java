package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.ScheduleBom.WorkTaskTypeData;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRank;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankRepository;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkTaskTypeDataService {

    private final WorkTaskTypeAreaRankRepository workTaskTypeAreaRankRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public WorkTaskTypeDataService(WorkTaskTypeAreaRankRepository workTaskTypeAreaRankRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.workTaskTypeAreaRankRepository = workTaskTypeAreaRankRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    public WorkTaskTypeData getWorkTaskTypeData(List<Long> workProjectSchemaIdList) {
        List<WorkTaskTypeAreaRankDto> workTaskTypeAreaRankDtos = workTaskTypeAreaRankRepository.findAll().stream().map(WorkTaskTypeAreaRank::convertToDto).collect(Collectors.toList());
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = workProjectSeriesSchemaRepository.findAllById(workProjectSchemaIdList).stream().map(WorkProjectSeriesSchema::convertToDto).toList();

        int taskTypeByAssetClassificationMaxRank = workTaskTypeAreaRankDtos.stream().mapToInt(WorkTaskTypeAreaRankDto::assetClassificationRank).max().orElse(0);
        int taskTypesByPartyClassificationMaxRank = workTaskTypeAreaRankDtos.stream().mapToInt(WorkTaskTypeAreaRankDto::providerClassificationRank).max().orElse(0);
        int smallestMaxRank = Math.min(taskTypeByAssetClassificationMaxRank, taskTypesByPartyClassificationMaxRank);
        ResourceClassificationType primaryResourceClassificationType = taskTypeByAssetClassificationMaxRank == smallestMaxRank ? ResourceClassificationType.ASSET : ResourceClassificationType.PARTY;

        return new WorkTaskTypeData(
                workTaskTypeAreaRankDtos,
                workProjectSeriesSchemaDtos,
                primaryResourceClassificationType
        );
    }

}
