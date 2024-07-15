package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Bespoke.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.AssetRoleBulkRequestProcessor;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.ProviderRoleBulkRequestProcessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeneratorService {

    private final ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor;

    private final AssetRoleBulkRequestProcessor assetRoleBulkRequestProcessor;

    public GeneratorService(ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor, AssetRoleBulkRequestProcessor assetRoleBulkRequestProcessor) {
        this.providerRoleBulkRequestProcessor = providerRoleBulkRequestProcessor;
        this.assetRoleBulkRequestProcessor = assetRoleBulkRequestProcessor;
    }

    @Transactional
    public List<ProviderRoleDto> generateProviderRoles(BulkRepeatPostRequest<ProviderRolePostRequest> postRequest) {
        return providerRoleBulkRequestProcessor.handleBulkRequest(postRequest)
                .stream()
                .map(ProviderRole::convertToDto)
                .toList();
    }

    @Transactional
    public List<AssetRoleDto> generateAssetRoles(BulkRepeatPostRequest<AssetRolePostRequest> postRequest) {
        return assetRoleBulkRequestProcessor.handleBulkRequest(postRequest)
                .stream()
                .map(AssetRole::convertToDto)
                .toList();
    }
}
