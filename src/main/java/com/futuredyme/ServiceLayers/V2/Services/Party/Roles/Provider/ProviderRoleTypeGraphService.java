package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class ProviderRoleTypeGraphService extends AbstractGraphService<
        ProviderRoleType, ProviderRoleTypeDto, ProviderRoleTypeClosure> {

    private final ProviderRoleTypeService providerRoleTypeService;

    private final ProviderRoleTypeBatchService providerRoleTypeBatchService;

    private final ProviderRoleTypeClosureRepository providerRoleTypeClosureRepository;

    public ProviderRoleTypeGraphService(ProviderRoleTypeService providerRoleTypeService, ProviderRoleTypeBatchService providerRoleTypeBatchService, ProviderRoleTypeClosureRepository providerRoleTypeClosureRepository) {
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleTypeBatchService = providerRoleTypeBatchService;
        this.providerRoleTypeClosureRepository = providerRoleTypeClosureRepository;
    }

    @Override
    protected GenericClosureService<ProviderRoleType> getGenericClosureService() {
        return null;
    }

    @Override
    protected Class<ProviderRoleType> getEntityClass() {
        return null;
    }

    @Override
    protected Class<ProviderRoleTypeClosure> getEntityClosureClass() {
        return null;
    }

    @Override
    protected AbstractBaseService<ProviderRoleType, ProviderRoleTypeDto, Long> getBaseService() {
        return providerRoleTypeService;
    }

    @Override
    protected AbstractBatchService<ProviderRoleType, ProviderRoleTypeDto, Long> getBatchingService() {
        return providerRoleTypeBatchService;
    }

    @Override
    protected JpaRepository<ProviderRoleTypeClosure, Long> getClosureRepository() {
        return providerRoleTypeClosureRepository;
    }
}
