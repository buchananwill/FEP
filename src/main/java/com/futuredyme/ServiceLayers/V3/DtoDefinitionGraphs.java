package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.Utils.StringConventionFormatter;
import com.futuredyme.ServiceLayers.V2.Services.Asset.*;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainBatchService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainGraphService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.*;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;

import java.util.Arrays;

public enum DtoDefinitionGraphs {

    ASSET(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    AssetGraphService.class
            )
    ),


    ASSET_ROLE_TYPE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    AssetRoleTypeGraphService.class
            )
    ),


    ASSET_TYPE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    AssetTypeGraphService.class
            )
    ),


    INIT_JSON_TEMPLATE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    InitJsonTemplateGraphService.class
            )
    ),

    KNOWLEDGE_DOMAIN(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    KnowledgeDomainGraphService.class
            )
    ),


    ORGANIZATION(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    OrganizationGraphService.class
            )
    ),

    ORGANIZATION_TYPE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    OrganizationTypeGraphService.class
            )
    ),


    PROVIDER_ROLE_TYPE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    ProviderRoleTypeGraphService.class
            )
    ),


    USER_ROLE_TYPE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    UserRoleTypeGraphService.class
            )
    ),


    WORK_SCHEMA_NODE(
            new DtoGraphProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    WorkSchemaNodeGraphService.class
            )
    );

    private final DtoGraphProcessingContext<?, ?> processingContext;

    DtoDefinitionGraphs(DtoGraphProcessingContext<?, ?> dataProcessingContext) {
        this.processingContext = dataProcessingContext;
    }

    public static DtoGraphProcessingContext<?, ?> getProcessingContextFromUrlVariable(String name) {
        return DtoDefinitionGraphs.fromUrlVariable(name).getContext();
    }

    public DtoGraphProcessingContext<?, ?> getContext() {
        return processingContext;
    }

    public static DtoDefinitionGraphs fromUrlVariable(String name) {
        return DtoDefinitionGraphs.valueOf(StringConventionFormatter.kebabToUpperSnakeCase(name));
    }

    public static boolean includes(String s) {
        return Arrays.stream(DtoDefinitionGraphs.values())
                .anyMatch(e -> e.name().equals(s));
    }
}
