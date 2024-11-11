package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class KnowledgeLevelBatchService extends AbstractBatchService<KnowledgeLevel, KnowledgeLevelDto, Long> {

    private final KnowledgeLevelService knowledgeLevelService;

    public KnowledgeLevelBatchService(KnowledgeLevelService knowledgeLevelService) {
        this.knowledgeLevelService = knowledgeLevelService;
    }

    @Override
    protected AbstractBaseService<KnowledgeLevel, KnowledgeLevelDto, Long> getAbstractBaseService() {
        return knowledgeLevelService;
    }

    @Transactional
    @Override
    public List<KnowledgeLevelDto> updateEntitiesFromDtoListAndSave(List<KnowledgeLevelDto> knowledgeLevelDtos) {
        if (knowledgeLevelDtos.isEmpty()) return List.of();
        KnowledgeLevelDto knowledgeLevelDto = knowledgeLevelDtos.get(0);
        KnowledgeLevel knowledgeLevel = this.getAbstractBaseService().getEntityById(knowledgeLevelDto.getId());
        Integer currentLevelOrdinal = knowledgeLevel.getLevelOrdinal();
        Integer proposedOrdinal = knowledgeLevelDto.getLevelOrdinal();
        if (proposedOrdinal.equals(currentLevelOrdinal)) return super.updateEntitiesFromDtoListAndSave(knowledgeLevelDtos);
        List<KnowledgeLevelDto> mutableList = new ArrayList<>(knowledgeLevelDtos);
        Comparator<KnowledgeLevelDto> knowledgeLevelDtoComparator = Comparator.comparingInt(KnowledgeLevelDto::getLevelOrdinal);
        if (currentLevelOrdinal < proposedOrdinal) {
            mutableList.sort(knowledgeLevelDtoComparator.reversed());
        } else {
            mutableList.sort(knowledgeLevelDtoComparator);
        }
        return mutableList.stream().map(dto -> this.knowledgeLevelService.putEntity(dto.getId(), dto)).toList();
    }
}
