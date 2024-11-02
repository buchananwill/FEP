package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.Patch;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.ui.ColorService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Service
public class KnowledgeDomainService extends AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainRepository knowledgeDomainRepository;

    private final ColorService colorService;

    public KnowledgeDomainService(KnowledgeDomainRepository knowledgeDomainRepository, ColorService colorService) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.colorService = colorService;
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
        Specification<KnowledgeDomain> name = SpecificationUtils.createSpecification(root -> root.get("name"), domainDtoName);
        Color colorOrNull = Optional.ofNullable(knowledgeDomainDto.getColor()).map(colorService::getOrCreateEntity).orElse(null);
        Specification<KnowledgeDomain> colorSpecification = SpecificationUtils.createColorSpecification(KnowledgeDomain.class, colorOrNull);
        return name.and(colorSpecification);
    }


    @Override
    protected PatchFromDto<KnowledgeDomain, KnowledgeDomainDto> getPatchingFunction() {
        return ((knowledgeDomain, knowledgeDomainDto) -> {
            Patch.applyIfPresentAndDifferent(
                    knowledgeDomainDto::getColor,
                    colorService::getOrCreateEntity,
                    knowledgeDomain::getColor,
                    knowledgeDomain::setColor
            );
            Patch.applyIfPresentAndDifferent(
                    knowledgeDomainDto::getName,
                    Function.identity(),
                    knowledgeDomain::getName,
                    knowledgeDomain::setName
            );
            Patch.applyIfNullOrDifferent(
                    knowledgeDomainDto::getShortCode,
                    Function.identity(),
                    knowledgeDomain::getShortCode,
                    knowledgeDomain::setShortCode
            );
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

    public Map<String, KnowledgeDomain> getEntitiesByName(Set<String> knowledgeDomainNames) {
        List<KnowledgeDomain> byNameIn = knowledgeDomainRepository.findByNameIn(knowledgeDomainNames);
                return MappingFunctions.getNameToEntityMap(byNameIn);
    }

}
