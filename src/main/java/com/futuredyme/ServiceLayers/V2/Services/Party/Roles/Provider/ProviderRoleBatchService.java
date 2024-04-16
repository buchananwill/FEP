package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class ProviderRoleBatchService extends AbstractBatchWithTypeService<
        ProviderRole,
        ProviderRoleDto,
        Long,
        ProviderRoleType,
        ProviderRoleTypeDto
        > {

    private final ProviderRoleTypeBatchService providerRoleTypeService;

    private final ProviderRoleService providerRoleService;

    public ProviderRoleBatchService(ProviderRoleTypeBatchService providerRoleTypeService, ProviderRoleService providerRoleService) {
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleService = providerRoleService;
    }


    @Override
    protected AbstractBaseWithTypeService<ProviderRole, ProviderRoleDto, Long, ProviderRoleType, ProviderRoleTypeDto> getBaseWithTypeService() {
        return providerRoleService;
    }

    @Override
    protected AbstractBatchService<ProviderRoleType, ProviderRoleTypeDto, Long> getBatchServiceForType() {
        return providerRoleTypeService;
    }

    @Override
    protected Function<ProviderRoleDto, ProviderRoleTypeDto> getTypeDtoAccessor() {
        return ProviderRoleDto::type;
    }

    @Override
    protected BiConsumer<ProviderRole, ProviderRoleType> getEntityTypeSetter() {
        return (ProviderRole::setType);
    }
}
