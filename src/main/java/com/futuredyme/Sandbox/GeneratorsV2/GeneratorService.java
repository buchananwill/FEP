package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeneratorService {

    private final ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor;

    public GeneratorService(ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor) {
        this.providerRoleBulkRequestProcessor = providerRoleBulkRequestProcessor;
    }

    @Transactional
    public List<ProviderRoleDto> generateProviderRoles(BulkRepeatPostRequest<ProviderRolePostRequest> postRequest) {
        return providerRoleBulkRequestProcessor.handleBulkRequest(postRequest)
                .stream()
                .map(ProviderRole::convertToDto)
                .toList();
    }
}
