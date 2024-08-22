package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
public class KnowledgeDomainService extends AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainRepository knowledgeDomainRepository;

    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    public KnowledgeDomainService(KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelSeriesService knowledgeLevelSeriesService) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
    }


    @Override
    protected Function<KnowledgeDomainDto, KnowledgeDomain> getEntityCreationFunction() {
        return (knowledgeDomainDto -> {
            String name = knowledgeDomainDto.getName();
            KnowledgeDomain knowledgeDomain = new KnowledgeDomain(name);
            getPatchingFunction().apply(knowledgeDomain, knowledgeDomainDto);
            return knowledgeDomain;
        });
    }

    @Override
    protected Specification<KnowledgeDomain> createSpecFromDto(KnowledgeDomainDto knowledgeDomainDto) {
        String domainDtoName = knowledgeDomainDto.getName();
        return SpecificationUtils.createSpecification(root -> root.get("name"), domainDtoName);
    }

    @Override
    @Transactional
    public KnowledgeDomain getOrCreateEntity(KnowledgeDomainDto knowledgeDomainDto) {
        Long id = knowledgeDomainDto.getId();
        if (id != null) {
            Optional<KnowledgeDomain> byId = getRepository().findById(id);
            if (byId.isPresent()) return byId.get();
        }
        List<KnowledgeDomain> entitiesFromDtoExampleList = getEntitiesFromDtoExampleList(List.of(knowledgeDomainDto));
        if (!entitiesFromDtoExampleList.isEmpty()) return entitiesFromDtoExampleList.get(0);
        return getEntityCreateAndSaveFunction().apply(knowledgeDomainDto);
    }

    @Override
    protected PatchFromDto<KnowledgeDomain, KnowledgeDomainDto> getPatchingFunction() {
        return ((knowledgeDomain, knowledgeDomainDto) -> {
            String name = knowledgeDomainDto.getName();
            if (!knowledgeDomain.getName().equals(name))
                knowledgeDomain.setName(name);
            if (knowledgeDomain.getShortCode() == null || !knowledgeDomain.getShortCode().equals(knowledgeDomainDto.getShortCode())) {
                knowledgeDomain.setShortCode(knowledgeDomainDto.getShortCode());
            }
            return knowledgeDomain;
        });
    }

    @Override
    protected JpaRepository<KnowledgeDomain, Long> getRepository() {
        return knowledgeDomainRepository;
    }

    @Override
    protected JpaSpecificationExecutor<KnowledgeDomain> getSpecificationExecutor() {
        return knowledgeDomainRepository;
    }
}
