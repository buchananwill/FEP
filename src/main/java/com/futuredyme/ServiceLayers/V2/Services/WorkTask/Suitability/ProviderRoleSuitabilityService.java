package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.WorkTaskTypeToPartyClassificationDto;
import com.futuredyme.EntityViews.WorkTaskTypeToPartyClassificationRepository;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class ProviderRoleSuitabilityService extends AbstractTriIntersectionService<
        ProviderRoleTypeWorkTaskTypeSuitability,
        ProviderRoleTypeWorkTaskTypeSuitabilityDto,
        Party,
        Long,
        WorkTaskType,
        Long,
        ProviderRoleType,
        Long> {

    private final ProviderRoleTypeRepository providerRoleTypeRepository;

    private final PartyRepository partyRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;
    private final WorkTaskTypeToPartyClassificationRepository workTaskTypeToPartyClassificationRepository;

    public ProviderRoleSuitabilityService(ProviderRoleTypeRepository providerRoleTypeRepository, PartyRepository partyRepository, WorkTaskTypeRepository workTaskTypeRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository
            , WorkTaskTypeToPartyClassificationRepository workTaskTypeToPartyClassificationRepository
    ) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.partyRepository = partyRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.workTaskTypeToPartyClassificationRepository = workTaskTypeToPartyClassificationRepository;
    }

    @Override
    protected PatchFromDto<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto> getPatchingFunction() {
        return ((providerRoleTypeWorkTaskTypeSuitability, providerRoleTypeWorkTaskTypeSuitabilityDto) -> {
            providerRoleTypeWorkTaskTypeSuitability.setRating(providerRoleTypeWorkTaskTypeSuitabilityDto.rating());
            return providerRoleTypeWorkTaskTypeSuitability;
        });
    }

    @Override
    protected JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, Long> getRepository() {
        return providerRoleTypeWorkTaskTypeSuitabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRoleTypeWorkTaskTypeSuitability> getSpecificationExecutor() {
        return providerRoleTypeWorkTaskTypeSuitabilityRepository;
    }

    @Override
    protected Specification<ProviderRoleTypeWorkTaskTypeSuitability> createSpecFromDto(ProviderRoleTypeWorkTaskTypeSuitabilityDto providerRoleTypeWorkTaskTypeSuitabilityDto) {
        Specification<ProviderRoleTypeWorkTaskTypeSuitability> specificationInRowList = getSpecificationInRowList(
                Optional.ofNullable(providerRoleTypeWorkTaskTypeSuitabilityDto.getIdEntityA()).map(List::of).orElse(new ArrayList<>()));
        Specification<ProviderRoleTypeWorkTaskTypeSuitability> specificationInColumnList = getSpecificationInColumnList(
                Optional.ofNullable(providerRoleTypeWorkTaskTypeSuitabilityDto.getIdEntityB()).map(List::of).orElse(new ArrayList<>()));
        Specification<ProviderRoleTypeWorkTaskTypeSuitability> specificationLayerId = getSpecificationLayerId(providerRoleTypeWorkTaskTypeSuitabilityDto.getIdEntityC());
        return specificationLayerId
                .and(specificationInColumnList)
                .and(specificationInRowList);
    }


    @Override
    protected JpaRepository<Party, Long> getRowEntityUJpaRepository() {
        return partyRepository;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getColumnEntityJpaRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected Predicate<ProviderRoleTypeWorkTaskTypeSuitabilityDto> getSaveTransientEntityPredicate() {
        return providerRoleTypeWorkTaskTypeSuitabilityDto -> providerRoleTypeWorkTaskTypeSuitabilityDto.rating() > 0;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkTaskType.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return Party.CAMEL_CASE;
    }

    @Override
    protected JpaRepository<ProviderRoleType, Long> getLayerRepository() {
        return providerRoleTypeRepository;
    }

    @Override
    protected BiFunction<WorkTaskType, Party, ProviderRoleTypeWorkTaskTypeSuitability> getIntersectionMapper(ProviderRoleType layerContext) {
        return ((workTaskType, party) -> new ProviderRoleTypeWorkTaskTypeSuitability(party, layerContext, workTaskType));
    }

    @Override
    protected String getEntityCFieldName() {
        return ProviderRoleType.CAMEL_CASE;
    }

    @Transactional(readOnly = true)
    public List<WorkTaskTypeToPartyClassificationDto> getWttToPartyClassifications() {
        return workTaskTypeToPartyClassificationRepository.findAll().stream().map(wttc -> new WorkTaskTypeToPartyClassificationDto(wttc.getId(), wttc.getPartySubset(), wttc.getWorkTaskTypeToPartyClass())).toList();
    }


}
