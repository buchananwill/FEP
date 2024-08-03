package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class ProviderRoleAvailabilityService extends AbstractBiIntersectionService<ProviderRoleAvailability, ProviderRoleAvailabilityDto, ProviderRole,Long, CycleSubspan, Long> {

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;

    private final ProviderRoleRepository providerRoleRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    public ProviderRoleAvailabilityService(ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleRepository providerRoleRepository, CycleSubspanRepository cycleSubspanRepository) {
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.providerRoleRepository = providerRoleRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
    }

    @Override
    protected PatchFromDto<ProviderRoleAvailability, ProviderRoleAvailabilityDto> getPatchingFunction() {
        return (providerRoleAvailability, providerRoleAvailabilityDto) -> {
            providerRoleAvailability.setAvailabilityCode(AvailabilityCode.values()[providerRoleAvailabilityDto.availabilityCode()]);
            return providerRoleAvailability;
        };
    }

    @Override
    protected JpaRepository<ProviderRoleAvailability, Long> getRepository() {
        return providerRoleAvailabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRoleAvailability> getSpecificationExecutor() {
        return providerRoleAvailabilityRepository;
    }

    @Override
    protected BiFunction<CycleSubspan, ProviderRole, ProviderRoleAvailability> getIntersectionMapper() {
        return ((cycleSubspan, providerRole) -> new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.FALSE));
    }

    @Override
    protected CycleSubspanDto convertColumnEntityToDto(CycleSubspan cycleSubspan) {
        return cycleSubspan.convertToDto();
    }

    @Override
    protected ProviderRoleDto convertRowEntityToDto(ProviderRole providerRole) {
        return providerRole.convertToDto();
    }

    @Override
    protected JpaRepository<ProviderRole, Long> getRowEntityUJpaRepository() {
        return providerRoleRepository;
    }

    @Override
    protected JpaRepository<CycleSubspan, Long> getColumnEntityJpaRepository() {
        return cycleSubspanRepository;
    }

    @Override
    protected Predicate<ProviderRoleAvailabilityDto> getSaveTransientEntityPredicate() {
        return providerRoleAvailabilityDto -> !AvailabilityCode.values()[(providerRoleAvailabilityDto.availabilityCode())].equals(AvailabilityCode.FALSE);
    }

    @Override
    protected String getEntityBFieldName() {
        return CycleSubspan.CAMEL_CASE;
    }

    @Override
    protected String getEntityAFieldName() {
        return ProviderRole.CAMEL_CASE;
    }
}
