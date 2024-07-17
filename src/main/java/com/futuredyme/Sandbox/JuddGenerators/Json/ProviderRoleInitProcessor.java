package com.futuredyme.Sandbox.JuddGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.BulkRequestProcessorList;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.ProviderRoleBulkRequestProcessor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProviderRoleInitProcessor extends AbstractBulkRequestJsonProcessor<ProviderRolePostRequest, ProviderRole> {

    private final ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor;

    public ProviderRoleInitProcessor(ObjectMapper objectMapper, ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor) {
        super(objectMapper);
        this.providerRoleBulkRequestProcessor = providerRoleBulkRequestProcessor;
    }

    @Override
    protected BulkRequestProcessorList<ProviderRolePostRequest, ProviderRole> getProcessor() {
        return providerRoleBulkRequestProcessor;
    }

    @Override
    protected TypeReference<List<BulkRepeatPostRequest<ProviderRolePostRequest>>> getTypeReference() {
        return new TypeReference<>() {
        };
    }
}
