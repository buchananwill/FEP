package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Service
public class KnowledgeLevelService extends AbstractBaseService<KnowledgeLevel, KnowledgeLevelDto, Long> {
    
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    public KnowledgeLevelService(KnowledgeLevelRepository knowledgeLevelRepository, KnowledgeLevelSeriesService knowledgeLevelSeriesService) {
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
    }

    @Override
    protected Function<KnowledgeLevelDto, KnowledgeLevel> getEntityCreationFunction() {
        return (knowledgeLevelDto -> {
            Long knowledgeLevelSeriesId = knowledgeLevelDto.getKnowledgeLevelSeriesId();
            String name = knowledgeLevelDto.getName();
            Integer levelOrdinal = knowledgeLevelDto.getLevelOrdinal();
            KnowledgeLevelSeries referenceById = getKnowledgeLevelSeriesReference(knowledgeLevelSeriesId);
            return new KnowledgeLevel(name, levelOrdinal, referenceById);

        });
    }

    @NotNull
    private KnowledgeLevelSeries getKnowledgeLevelSeriesReference(Long knowledgeLevelSeriesId) {
        return knowledgeLevelSeriesService.getRepository().getReferenceById(knowledgeLevelSeriesId);
    }

    @Override
    protected PatchFromDto<KnowledgeLevel, KnowledgeLevelDto> getPatchingFunction() {
        return ((knowledgeLevel, knowledgeLevelDto) -> {
            String name = knowledgeLevelDto.getName();
            if (!knowledgeLevel.getName().equals(name))
                knowledgeLevel.setName(name);
            if (!knowledgeLevel.getLevelOrdinal().equals(knowledgeLevelDto.getLevelOrdinal()))
                knowledgeLevel.setLevelOrdinal(knowledgeLevelDto.getLevelOrdinal());
            Long knowledgeLevelSeriesId = knowledgeLevelDto.getKnowledgeLevelSeriesId();
            if (!knowledgeLevel.getKnowledgeLevelSeries().getId().equals(knowledgeLevelSeriesId)) {
                KnowledgeLevelSeries knowledgeLevelSeriesReference = getKnowledgeLevelSeriesReference(knowledgeLevelSeriesId);
                knowledgeLevel.setKnowledgeLevelSeries(knowledgeLevelSeriesReference);
            }
            return knowledgeLevel;
        });
    }

    @Override
    protected JpaRepository<KnowledgeLevel, Long> getRepository() {
        return knowledgeLevelRepository;
    }

    @Override
    protected JpaSpecificationExecutor<KnowledgeLevel> getSpecificationExecutor() {
        return knowledgeLevelRepository;
    }

    @Override
    protected Specification<KnowledgeLevel> createSpecFromDto(KnowledgeLevelDto knowledgeLevelDto) {
        Long knowledgeLevelSeriesId = knowledgeLevelDto.getKnowledgeLevelSeriesId();
        Integer levelOrdinal = knowledgeLevelDto.getLevelOrdinal();
        Specification<KnowledgeLevel> specification = SpecificationUtils.createSpecification(root -> root.get("levelOrdinal"), levelOrdinal);
        Specification<KnowledgeLevel> and = SpecificationUtils.createSpecification(root -> root.get("knowledgeLevelSeries").get("id"), knowledgeLevelSeriesId);
        return specification.and(and);
    }

    public Map<String, KnowledgeLevel> getEntitiesByName(Set<String> knowledgeLevelNames) {
        return MappingFunctions.getNameToEntityMap(knowledgeLevelRepository.findByNameIn(knowledgeLevelNames));
    }
}
