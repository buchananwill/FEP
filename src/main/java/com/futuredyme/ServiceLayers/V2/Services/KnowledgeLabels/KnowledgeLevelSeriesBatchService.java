package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeLevelSeriesBatchService extends AbstractBatchService<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> {

    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    public KnowledgeLevelSeriesBatchService(KnowledgeLevelSeriesService knowledgeLevelSeriesService) {
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
    }

    @Override
    public @NotNull List<KnowledgeLevelSeries> createAndSaveEntities(List<KnowledgeLevelSeriesDto> entityDto) {
        return entityDto.stream()
                .map(dto -> {
                    KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getOrCreateEntity(dto);
                    knowledgeLevelSeriesService.createLevelsIfPresent(dto.getKnowledgeLevels(), knowledgeLevelSeries);
                    return knowledgeLevelSeries;
                })
                .toList();

    }

    @Override
    protected AbstractBaseService<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> getAbstractBaseService() {
        return knowledgeLevelSeriesService;
    }
}
