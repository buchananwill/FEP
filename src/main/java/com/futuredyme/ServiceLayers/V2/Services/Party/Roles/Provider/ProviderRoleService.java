package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Sandbox.GeneratorsV2.ProviderRoleGenerator;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProviderRoleService extends AbstractBaseWithTypeService<
        ProviderRole,
        ProviderRoleDto,
        Long,
        ProviderRoleType,
        ProviderRoleTypeDto
        >{

    private final ProviderRoleRepository providerRoleRepository;

    private final ProviderRoleTypeService providerRoleTypeService;

    private final KnowledgeDomainRepository knowledgeDomainRepository;

    private final PartyRepository partyRepository;

    private final ProviderRoleGenerator providerRoleGenerator;



    public ProviderRoleService(ProviderRoleRepository providerRoleRepository, ProviderRoleTypeService providerRoleTypeService, KnowledgeDomainRepository knowledgeDomainRepository, PartyRepository partyRepository, ProviderRoleGenerator providerRoleGenerator) {
        this.providerRoleRepository = providerRoleRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.partyRepository = partyRepository;
        this.providerRoleGenerator = providerRoleGenerator;
    }

    @Override
    protected PatchFromDto<ProviderRole, ProviderRoleDto> getPatchingFunction() {
        return (providerRole, providerRoleDto) -> {
            ProviderRole applied = getPatchWithoutType().apply(providerRole, providerRoleDto);
            return updateType(applied, providerRoleDto);
        };

    }

    private ProviderRole updateType(ProviderRole providerRole, ProviderRoleDto providerRoleDto) {
        Long typeId = providerRole.getType().getId();
        Long typeIdFromDto = providerRoleDto.type().getId();
        if (!typeId.equals(typeIdFromDto)) {
            ProviderRoleType providerRoleType = providerRoleTypeService.getOrCreateEntity(providerRoleDto.type());
            providerRole.setType(providerRoleType);
        }
        return providerRole;
    }

    @Override
    protected JpaRepository<ProviderRole, Long> getRepository() {
        return providerRoleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRole> getSpecificationExecutor() {
        return providerRoleRepository;
    }

    @Override
    protected TypeService<ProviderRole, ProviderRoleType, ProviderRoleTypeDto> getTypeService() {
        return providerRoleTypeService;
    }

    @Override
    protected Specification<ProviderRole> createSpecFromDto(ProviderRoleDto providerRoleDto) {
        Long roleTypeId = providerRoleDto.type() != null ? providerRoleDto.type().getId() : null;
        String roleTypeName = providerRoleDto.type() != null ? providerRoleDto.type().getName() : null;
        Long knowledgeDomainId = providerRoleDto.knowledgeDomainId();
        String knowledgedDomainName = providerRoleDto.knowledgeDomainName();
        Specification<ProviderRole> specPartyId = SpecificationUtils.createSpecification(root -> root.get("party").get("id"), providerRoleDto.partyId());
        Specification<ProviderRole> specRoleTypeId = SpecificationUtils.createSpecification(root -> root.get("type").get("id"), roleTypeId);
        Specification<ProviderRole> specRoleTypeName = SpecificationUtils.createSpecification(root -> root.get("type").get("name"), roleTypeName);
        Specification<ProviderRole> specKnowledgeDomainId = SpecificationUtils.createSpecification(root -> root.get("knowledgeDomain").get("id"), knowledgeDomainId);
        Specification<ProviderRole> specKnowledgeDomainName = SpecificationUtils.createSpecification(root -> root.get("knowledgeDomain").get("name"), knowledgedDomainName);
        return specPartyId.and(specRoleTypeId).and(specRoleTypeName).and(specKnowledgeDomainId).and(specKnowledgeDomainName);
    }

    @Override
    protected BiFunction<ProviderRoleType, ProviderRoleDto, ProviderRole> getCreateEntityWithTypeAndDtoFunction() {
        return ((providerRoleType, providerRoleDto) -> {
            Optional<KnowledgeDomain> knowledgeDomainOptional = Optional.ofNullable(providerRoleDto.knowledgeDomainId())
                    .map(knowledgeDomainRepository::findById)
                    .flatMap(optional -> optional);
            Party party = partyRepository.findById(providerRoleDto.partyId()).orElseThrow();
            ProviderRole providerRole = knowledgeDomainOptional.map(knowledgeDomain -> new ProviderRole(knowledgeDomain, party)).orElseGet(() -> new ProviderRole(party));
            providerRole.setType(providerRoleType);
            return providerRole;
        });
    }

    @Override
    protected Function<ProviderRoleDto, ProviderRoleTypeDto> getTypeDtoFromDtoExtractor() {
        return ProviderRoleDto::type;
    }

    @Override
    protected PatchFromDto<ProviderRole, ProviderRoleDto> getPatchWithoutType() {
        return (providerRole, providerRoleDto) -> {
            updateKnowledgeDomain(providerRole, providerRoleDto);
            updateName(providerRole, providerRoleDto);
            return providerRole;
        };
    }

    private void updateKnowledgeDomain(ProviderRole providerRole, ProviderRoleDto providerRoleDto) {
        Long kdId = Optional.ofNullable(providerRole.getKnowledgeDomain()).map(KnowledgeDomain::getId).orElse(null);
        Long kdIdFromDto = providerRoleDto.knowledgeDomainId();
        if (kdIdFromDto == null) {
            providerRole.setKnowledgeDomain(null);
        } else if (!kdIdFromDto.equals(kdId)) {
            KnowledgeDomain knowledgeDomain = knowledgeDomainRepository.findById(kdIdFromDto).orElseThrow();
            providerRole.setKnowledgeDomain(knowledgeDomain);
        }
    }

    private void updateName(ProviderRole providerRole, ProviderRoleDto providerRoleDto) {
        String name = providerRole.getName();
        String nameFromDto = providerRoleDto.name();
        if (nameFromDto == null) {
            providerRole.setName(null);
        } else if (!nameFromDto.equals(name)) {
            providerRole.setName(nameFromDto);
        }
    }

    @Transactional
    public List<ProviderRole> generateProviderRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName) {
        return providerRoleGenerator.generateRoles(howMany, knowledgeDomainId, providerRoleTypeName);
    }

    @Transactional
    public Map<Long, List<ProviderRoleDto>> generateProviderRolesFromKnowledgeDomainMap(Map<Long, Integer> knowledgeDomainMap, String providerRoleTypeName) {
        return knowledgeDomainMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> generateProviderRoles(entry.getValue(), entry.getKey(), providerRoleTypeName).stream().map(ProviderRole::convertToDto).toList()
        ));
    }




}
