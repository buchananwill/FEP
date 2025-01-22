package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailability;
import com.futuredyme.Dto.Generic.Tertiary.AssetRoleAvailabilityDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailabilityRepository;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.GenericRoleAvailabilityService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;

@Service
public class AssetRoleAvailabilityService extends GenericRoleAvailabilityService<AssetRole, AssetRoleAvailability, AssetRoleAvailabilityDto> {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final CycleSubspanRepository cycleSubspanRepository;
    private final AssetRoleAvailabilityRepository assetRoleAvailabilityRepository;
    private final AssetRoleRepository assetRoleRepository;

    public AssetRoleAvailabilityService(EntityManager entityManager, CycleSubspanRepository cycleSubspanRepository,
                                        AssetRoleAvailabilityRepository assetRoleAvailabilityRepository,
                                        AssetRoleRepository assetRoleRepository) {
        this.entityManager = entityManager;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.assetRoleAvailabilityRepository = assetRoleAvailabilityRepository;
        this.assetRoleRepository = assetRoleRepository;
    }


    @Override
    protected JpaRepository<AssetRoleAvailability, Long> availabilityRepository() {
        return assetRoleAvailabilityRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRoleAvailability> roleSpecificationExecutor() {
        return assetRoleAvailabilityRepository;
    }

    @Override
    protected JpaRepository<AssetRole, Long> roleRepository() {
        return assetRoleRepository;
    }

    @Override
    protected CycleSubspanRepository cycleSubspanRepository() {
        return cycleSubspanRepository;
    }

    @Override
    protected BiFunction<CycleSubspan, AssetRole, AssetRoleAvailability> getIntersectionMapper() {
        return ((cycleSubspan, assetRole) -> new AssetRoleAvailability(assetRole, cycleSubspan, AvailabilityCode.FALSE));
    }

    @Override
    protected String getEntityAFieldName() {
        return AssetRole.CAMEL_CASE;
    }
}
