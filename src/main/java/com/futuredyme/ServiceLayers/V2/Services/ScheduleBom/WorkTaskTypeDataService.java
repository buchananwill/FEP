package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.ScheduleBom.WorkTaskTypeData;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndex;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexRepository;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkTaskTypeDataService {

    private final WorkTaskTypeAreaIndexRepository workTaskTypeAreaIndexRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public WorkTaskTypeDataService(WorkTaskTypeAreaIndexRepository workTaskTypeAreaIndexRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.workTaskTypeAreaIndexRepository = workTaskTypeAreaIndexRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    public WorkTaskTypeData getWorkTaskTypeData(List<Long> workProjectSchemaIdList) {
        List<WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtos = workTaskTypeAreaIndexRepository.findAll().stream().map(WorkTaskTypeAreaIndex::convertToDto).collect(Collectors.toList());
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = workProjectSeriesSchemaRepository.findAllById(workProjectSchemaIdList).stream().map(WorkProjectSeriesSchema::convertToDto).toList();

        int taskTypeByAssetClassificationMaxIndex = workTaskTypeAreaIndexDtos.stream().mapToInt(WorkTaskTypeAreaIndexDto::assetClassificationSetId).max().orElse(0);
        int taskTypesByPartyClassificationMaxIndex = workTaskTypeAreaIndexDtos.stream().mapToInt(WorkTaskTypeAreaIndexDto::providerClassificationSetId).max().orElse(0);
        int minIndex = Math.min(taskTypeByAssetClassificationMaxIndex, taskTypesByPartyClassificationMaxIndex);
        ResourceClassificationType classificationType = taskTypeByAssetClassificationMaxIndex == minIndex ? ResourceClassificationType.ASSET : ResourceClassificationType.PARTY;

        return new WorkTaskTypeData(
                workTaskTypeAreaIndexDtos,
                workProjectSeriesSchemaDtos,
                classificationType
        );
    }

}
