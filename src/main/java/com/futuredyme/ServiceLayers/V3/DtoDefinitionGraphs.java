package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.Utils.StringConventionFormatter;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateGraphService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.ui.UserGuideMarkdownGraphService;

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

    USER_GUIDE_MARKDOWN(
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
                    UserGuideMarkdownGraphService.class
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
