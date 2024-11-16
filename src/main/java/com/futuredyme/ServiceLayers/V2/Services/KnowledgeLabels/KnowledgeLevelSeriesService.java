package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelSeriesRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class KnowledgeLevelSeriesService extends AbstractBaseService<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> {

    private final KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;

    public KnowledgeLevelSeriesService(KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository,
                                       KnowledgeLevelRepository knowledgeLevelRepository) {
        this.knowledgeLevelSeriesRepository = knowledgeLevelSeriesRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
    }

    @Override
    protected Function<KnowledgeLevelSeriesDto, KnowledgeLevelSeries> getEntityCreateAndSaveFunction() {
        return (dto) -> {
            KnowledgeLevelSeries save = knowledgeLevelSeriesRepository.save(getEntityCreationFunction().apply(dto));
            List<KnowledgeLevelDto> knowledgeLevelDtos = dto.getKnowledgeLevels();
            createLevelsIfPresent(knowledgeLevelDtos, save);
            return save;
        };
    }

    protected void createLevelsIfPresent(List<KnowledgeLevelDto> knowledgeLevelDtos, KnowledgeLevelSeries savedKnowledgeLevelSeries) {
        if (knowledgeLevelDtos != null && !knowledgeLevelDtos.isEmpty()) {
            List<KnowledgeLevel> knowledgeLevels = knowledgeLevelDtos.stream()
                    .map(klDto -> new KnowledgeLevel(
                            klDto.getName(),
                            klDto.getLevelOrdinal(),
                            savedKnowledgeLevelSeries
                    ))
                    .toList();
            knowledgeLevelRepository.saveAll(knowledgeLevels);
        }
    }

    @Override
    protected Function<KnowledgeLevelSeriesDto, KnowledgeLevelSeries> getEntityCreationFunction() {
        return (knowledgeLevelSeriesDto -> {
            KnowledgeLevelSeries knowledgeLevelSeries = new KnowledgeLevelSeries(
                    knowledgeLevelSeriesDto.getName()
            );
            knowledgeLevelSeries.setKnowledgeLevelDescriptor(knowledgeLevelSeriesDto.getKnowledgeLevelDescriptor());
            return knowledgeLevelSeries;
        });
    }

    @Override
    protected PatchFromDto<KnowledgeLevelSeries, KnowledgeLevelSeriesDto> getPatchingFunction() {
        return ((knowledgeLevelSeries, knowledgeLevelSeriesDto) -> {

            if (!knowledgeLevelSeries.getName().equals(knowledgeLevelSeriesDto.getName()))
                knowledgeLevelSeries.setName(knowledgeLevelSeriesDto.getName());
            if (!knowledgeLevelSeries.getKnowledgeLevelDescriptor().equals(knowledgeLevelSeriesDto.getKnowledgeLevelDescriptor()))
                knowledgeLevelSeries.setKnowledgeLevelDescriptor(knowledgeLevelSeriesDto.getKnowledgeLevelDescriptor());

            return knowledgeLevelSeries;
        });
    }

    @Override
    protected JpaRepository<KnowledgeLevelSeries, Long> getRepository() {
        return knowledgeLevelSeriesRepository;
    }

    @Override
    protected JpaSpecificationExecutor<KnowledgeLevelSeries> getSpecificationExecutor() {
        return knowledgeLevelSeriesRepository;
    }

    @Override
    protected Specification<KnowledgeLevelSeries> createSpecFromDto(KnowledgeLevelSeriesDto knowledgeLevelSeriesDto) {
        String name = knowledgeLevelSeriesDto.getName();
        return (SpecificationUtils.createSpecification(root -> root.get("name"), name));
    }
}
