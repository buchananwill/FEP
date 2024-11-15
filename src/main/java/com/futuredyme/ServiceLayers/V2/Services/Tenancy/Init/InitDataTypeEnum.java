package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

public enum InitDataTypeEnum {

    WORK_SCHEMA_NODE(
            "WorkSchemaNode",
            new InitDataContext<>(
                    () -> new TypeReference<List<WorkSchemaNodeManualDefinitionDto>>() {
                    }, // Type reference
                    WorkSchemaNodeService.class, // Service class
                    WorkSchemaNodeService::postManualDefinitions // Service method
            )
    ),

    KNOWLEDGE_DOMAIN(
            "KnowledgeDomain",
            new InitDataContext<>(
                    () -> new TypeReference<>() {
                    },
                    KnowledgeDomainService.class,
                    KnowledgeDomainService::postWithKnowledgeDomainWithParentAndRgbDto
            )
    );

    @Getter
    private final String name;
    private final InitDataContext<?, ?> handler;

    InitDataTypeEnum(String name, InitDataContext<?, ?> handler) {
        this.name = name;
        this.handler = handler;
    }

    public static InitDataTypeEnum fromName(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name.equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown init data type: " + name));
    }

    public InitDataContext<?, ?> getContext() {
        return handler;
    }
}
