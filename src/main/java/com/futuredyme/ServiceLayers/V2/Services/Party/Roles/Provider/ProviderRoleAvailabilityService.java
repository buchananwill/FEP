package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.GenericRoleAvailabilityService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;

@Service
public class ProviderRoleAvailabilityService extends GenericRoleAvailabilityService<ProviderRole, ProviderRoleAvailability, ProviderRoleAvailabilityDto> {

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;

    private final ProviderRoleRepository providerRoleRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    public ProviderRoleAvailabilityService(ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleRepository providerRoleRepository, CycleSubspanRepository cycleSubspanRepository) {
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.providerRoleRepository = providerRoleRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
    }

    @Override
    protected JpaRepository<ProviderRoleAvailability, Long> availabilityRepository() {
        return providerRoleAvailabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRoleAvailability> roleSpecificationExecutor() {
        return providerRoleAvailabilityRepository;
    }

    @Override
    protected JpaRepository<ProviderRole, Long> roleRepository() {
        return providerRoleRepository;
    }

    @Override
    protected CycleSubspanRepository cycleSubspanRepository() {
        return cycleSubspanRepository;
    }


    @Override
    protected BiFunction<CycleSubspan, ProviderRole, ProviderRoleAvailability> getIntersectionMapper() {
        return ((cycleSubspan, providerRole) -> new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.FALSE));
    }


    @Override
    protected String getEntityAFieldName() {
        return ProviderRole.CAMEL_CASE;
    }
}
