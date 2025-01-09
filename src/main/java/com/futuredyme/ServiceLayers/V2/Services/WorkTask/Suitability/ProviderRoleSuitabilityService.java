package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class ProviderRoleSuitabilityService extends AbstractTriIntersectionService<
        ProviderRoleTypeWorkTypeSuitability,
        ProviderRoleTypeWorkTypeSuitabilityDto,
        Party,
        Long,
        WorkType,
        Long,
        ProviderRoleType,
        Long> {

    private final ProviderRoleTypeRepository providerRoleTypeRepository;

    private final PartyRepository partyRepository;

    private final WorkTypeRepository workTypeRepository;

    private final ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository;

    public ProviderRoleSuitabilityService(ProviderRoleTypeRepository providerRoleTypeRepository, PartyRepository partyRepository, WorkTypeRepository workTypeRepository, ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository
    ) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.partyRepository = partyRepository;
        this.workTypeRepository = workTypeRepository;
        this.providerRoleTypeWorkTypeSuitabilityRepository = providerRoleTypeWorkTypeSuitabilityRepository;
    }

    @Override
    protected PatchFromDto<ProviderRoleTypeWorkTypeSuitability, ProviderRoleTypeWorkTypeSuitabilityDto> getPatchingFunction() {
        return ((providerRoleTypeWorkTypeSuitability, providerRoleTypeWorkTypeSuitabilityDto) -> {
            providerRoleTypeWorkTypeSuitability.setRating(providerRoleTypeWorkTypeSuitabilityDto.rating());
            return providerRoleTypeWorkTypeSuitability;
        });
    }

    @Override
    protected JpaRepository<ProviderRoleTypeWorkTypeSuitability, Long> getRepository() {
        return providerRoleTypeWorkTypeSuitabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRoleTypeWorkTypeSuitability> getSpecificationExecutor() {
        return providerRoleTypeWorkTypeSuitabilityRepository;
    }

    @Override
    protected Specification<ProviderRoleTypeWorkTypeSuitability> createSpecFromDto(ProviderRoleTypeWorkTypeSuitabilityDto providerRoleTypeWorkTypeSuitabilityDto) {
        Specification<ProviderRoleTypeWorkTypeSuitability> specificationInRowList = getSpecificationInRowList(
                Optional.ofNullable(providerRoleTypeWorkTypeSuitabilityDto.getIdEntityA()).map(List::of).orElse(new ArrayList<>()));
        Specification<ProviderRoleTypeWorkTypeSuitability> specificationInColumnList = getSpecificationInColumnList(
                Optional.ofNullable(providerRoleTypeWorkTypeSuitabilityDto.getIdEntityB()).map(List::of).orElse(new ArrayList<>()));
        Specification<ProviderRoleTypeWorkTypeSuitability> specificationLayerId = getSpecificationLayerId(providerRoleTypeWorkTypeSuitabilityDto.getIdEntityC());
        return specificationLayerId
                .and(specificationInColumnList)
                .and(specificationInRowList);
    }


    @Override
    protected JpaRepository<Party, Long> getRowEntityUJpaRepository() {
        return partyRepository;
    }

    @Override
    protected JpaRepository<WorkType, Long> getColumnEntityJpaRepository() {
        return workTypeRepository;
    }

    @Override
    protected Predicate<ProviderRoleTypeWorkTypeSuitabilityDto> getSaveTransientEntityPredicate() {
        return providerRoleTypeWorkTypeSuitabilityDto -> providerRoleTypeWorkTypeSuitabilityDto.rating() > 0;
    }

    @Override
    protected String getEntityBFieldName() {
        return WorkType.CAMEL_CASE;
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
    protected BiFunction<WorkType, Party, ProviderRoleTypeWorkTypeSuitability> getIntersectionMapper(ProviderRoleType layerContext) {
        return ((workTaskType, party) -> new ProviderRoleTypeWorkTypeSuitability(party, layerContext, workTaskType));
    }

    @Override
    protected String getEntityCFieldName() {
        return ProviderRoleType.CAMEL_CASE;
    }



}
