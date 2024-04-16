package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class ProviderRoleTypeBatchService extends AbstractBatchService<
        ProviderRoleType,
        ProviderRoleTypeDto,
        Long
        > {

    private final ProviderRoleTypeService providerRoleTypeService;

    public ProviderRoleTypeBatchService(ProviderRoleTypeService providerRoleTypeService) {
        this.providerRoleTypeService = providerRoleTypeService;
    }

    @Override
    protected AbstractBaseService<ProviderRoleType, ProviderRoleTypeDto, Long> getAbstractBaseService() {
        return providerRoleTypeService;
    }
}
