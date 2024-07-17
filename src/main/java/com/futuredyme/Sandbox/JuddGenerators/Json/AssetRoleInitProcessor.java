package com.futuredyme.Sandbox.JuddGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.Bespoke.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.AssetRoleBulkRequestProcessor;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.BulkRequestProcessorList;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssetRoleInitProcessor extends AbstractBulkRequestJsonProcessor<AssetRolePostRequest, AssetRole> implements InitFromJson<AssetRolePostRequest, AssetRole> {

    private final AssetRoleBulkRequestProcessor assetRoleBulkRequestProcessor;

    public AssetRoleInitProcessor(ObjectMapper objectMapper, AssetRoleBulkRequestProcessor assetRoleBulkRequestProcessor) {
        super(objectMapper);
        this.assetRoleBulkRequestProcessor = assetRoleBulkRequestProcessor;
    }

    @Override
    protected BulkRequestProcessorList<AssetRolePostRequest, AssetRole> getProcessor() {
        return assetRoleBulkRequestProcessor;
    }

    @Override
    protected TypeReference<List<BulkRepeatPostRequest<AssetRolePostRequest>>> getTypeReference() {
        return new TypeReference<>() {
        };
    }
}
