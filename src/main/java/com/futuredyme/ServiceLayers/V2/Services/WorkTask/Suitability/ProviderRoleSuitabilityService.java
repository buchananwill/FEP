package com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability;

import com.futuredyme.Dto.Generic.Secondary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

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

    public ProviderRoleSuitabilityService(ProviderRoleTypeRepository providerRoleTypeRepository, PartyRepository partyRepository, WorkTaskTypeRepository workTaskTypeRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.partyRepository = partyRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
    }

    @Override
    protected PatchFromDto<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto> getPuttingFunction() {
        return ((providerRoleTypeWorkTaskTypeSuitability, providerRoleTypeWorkTaskTypeSuitabilityDto) -> {
            providerRoleTypeWorkTaskTypeSuitability.setRating(providerRoleTypeWorkTaskTypeSuitability.getRating());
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
}
