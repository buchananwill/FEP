package com.futuredyme.Sandbox.SchoolGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.BulkRequestProcessorList;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.ProviderRoleBulkRequestProcessor;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRolePostRequestHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;

@Component
public class ProviderRoleInitProcessorV2 extends AbstractInitFromJson<RolePostRequest<PersonDto>, ProviderRole> {

    private final ObjectMapper objectMapper;
    private final ProviderRolePostRequestHandler providerRolePostRequestHandler;

    public ProviderRoleInitProcessorV2(@Qualifier("objectMapper") ObjectMapper objectMapper, ProviderRolePostRequestHandler providerRolePostRequestHandler) {
        super();
        this.objectMapper = objectMapper;
        this.providerRolePostRequestHandler = providerRolePostRequestHandler;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<RolePostRequest<PersonDto>>> typeReference = new TypeReference<>() {
        };
        List<RolePostRequest<PersonDto>> rolePostRequests = objectMapper.readValue(jsonStream, typeReference);
        providerRolePostRequestHandler.handleBatchPostRequest(rolePostRequests);
    }
}
