package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Dto.ScheduleBom.WorkTypeData;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.EntityViews.WorkTypeAreaRank;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.EntityViews.WorkTypeAreaRankRepository;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkTypeDataService {

    private final WorkTypeAreaRankRepository workTypeAreaRankRepository;
    private final WorkSchemaRepository workSchemaRepository;

    public WorkTypeDataService(WorkTypeAreaRankRepository workTypeAreaRankRepository, WorkSchemaRepository workSchemaRepository) {
        this.workTypeAreaRankRepository = workTypeAreaRankRepository;
        this.workSchemaRepository = workSchemaRepository;
    }

    public WorkTypeData getWorkTypeData(List<Long> workProjectSchemaIdList) {
        List<WorkTypeAreaRankDto> workTypeAreaRankDtos = workTypeAreaRankRepository.findAll().stream().map(WorkTypeAreaRank::convertToDto).collect(Collectors.toList());
        List<WorkSchemaDto> workSchemaDtos = workSchemaRepository.findAllById(workProjectSchemaIdList).stream().map(WorkSchema::convertToDto).toList();

        int taskTypeByAssetClassificationMaxRank = workTypeAreaRankDtos.stream().mapToInt(WorkTypeAreaRankDto::assetClassificationRank).max().orElse(0);
        int taskTypesByPartyClassificationMaxRank = workTypeAreaRankDtos.stream().mapToInt(WorkTypeAreaRankDto::providerClassificationRank).max().orElse(0);
        int smallestMaxRank = Math.min(taskTypeByAssetClassificationMaxRank, taskTypesByPartyClassificationMaxRank);
        ResourceClassificationType primaryResourceClassificationType = taskTypeByAssetClassificationMaxRank == smallestMaxRank ? ResourceClassificationType.ASSET : ResourceClassificationType.PARTY;

        return new WorkTypeData(
                workTypeAreaRankDtos,
                workSchemaDtos,
                primaryResourceClassificationType
        );
    }

}
