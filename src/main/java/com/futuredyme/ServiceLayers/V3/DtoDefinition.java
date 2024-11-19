package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;

public enum DtoDefinition {

    WORK_TASK_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class
            )
    )
    ;

    private final DtoProcessingContext<?, ?> handler;

    DtoDefinition(DtoProcessingContext<?, ?> dataProcessingContext) {
        this.handler = dataProcessingContext;
    }

    public static DtoDefinition fromUrlVariable(String name) {
        return DtoDefinition.valueOf(name.replace("-", "_").toUpperCase());
    }

    public static DtoProcessingContext<?,?> getProcessingContextFromUrlVariable(String name) {
        return DtoDefinition.fromUrlVariable(name).getContext();
    }

    public DtoProcessingContext<?, ?> getContext() {
        return handler;
    }
}
