package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.V2.Services.Tenancy.FlywayOperation;

public record FlywayOperationRequest(String schemaName, FlywayOperation beginWith, FlywayOperation finishWith, Long targetTemplateId) {
}
