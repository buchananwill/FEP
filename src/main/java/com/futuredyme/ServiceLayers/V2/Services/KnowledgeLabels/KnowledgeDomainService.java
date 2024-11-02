package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.Generic.Primary.ColorDto;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.mapping.KnowledgeDomainMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.Entities.ui.ColorDtoUtil;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class KnowledgeDomainService extends AbstractBaseService<KnowledgeDomain, KnowledgeDomainDto, Long> {

    private final KnowledgeDomainRepository knowledgeDomainRepository;

    private final ColorService colorService;
    private final KnowledgeDomainMapper knowledgeDomainMapper;

    public KnowledgeDomainService(KnowledgeDomainRepository knowledgeDomainRepository, ColorService colorService,
                                  KnowledgeDomainMapper knowledgeDomainMapper) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.colorService = colorService;
        this.knowledgeDomainMapper = knowledgeDomainMapper;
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

    @Transactional
    public List<KnowledgeDomainDto> postWithKnowledgeDomainWithParentAndRgbDto(List<KnowledgeDomainsWithParentAndRgbDto> dtoList) {
        List<KnowledgeDomain> list = dtoList.stream().map(dto ->
                {
                    ColorDto colorDto = ColorDtoUtil.fromCssRgb(dto.cssRgb(), dto.name() + "_color");
                    KnowledgeDomain knowledgeDomain = new KnowledgeDomain(dto.name(), dto.shortCode());
                    knowledgeDomain.setColorFromDto(colorDto);
                    return knowledgeDomain;
                }
        ).toList();
        knowledgeDomainRepository.saveAllAndFlush(list);
        Map<String, KnowledgeDomain> nameToEntityMap = MappingFunctions.getNameToEntityMap(list);
        dtoList.stream().filter(dto -> dto.parentKnowledgeDomain() != null)
                .forEach(dto -> {
                    nameToEntityMap.get(dto.name()).getClosureManager().attachToParent(nameToEntityMap.get(dto.parentKnowledgeDomain()));
                });
        knowledgeDomainRepository.flush();
        return list.stream().map(knowledgeDomainMapper::toDto).collect(Collectors.toList());
    }

}
