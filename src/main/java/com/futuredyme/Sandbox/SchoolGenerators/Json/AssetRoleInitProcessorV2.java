package com.futuredyme.Sandbox.SchoolGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRolePostRequestHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class AssetRoleInitProcessorV2 extends AbstractInitFromJson<RolePostRequest<AssetDto>, AssetRole> {

    private final ObjectMapper objectMapper;
    private final AssetRolePostRequestHandler assetRolePostRequestHandler;

    public AssetRoleInitProcessorV2(@Qualifier("objectMapper") ObjectMapper objectMapper, AssetRolePostRequestHandler assetRolePostRequestHandler) {
        super();
        this.objectMapper = objectMapper;
        this.assetRolePostRequestHandler = assetRolePostRequestHandler;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<RolePostRequest<AssetDto>>> typeReference = new TypeReference<>() {
        };
        List<RolePostRequest<AssetDto>> rolePostRequests = objectMapper.readValue(jsonStream, typeReference);
        assetRolePostRequestHandler.handleBatchPostRequest(rolePostRequests);
    }
}
