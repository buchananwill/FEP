package com.futuredyme.ServiceLayers.Config;

import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.task.TaskDecorator;

public class SchemaContextDecorator implements TaskDecorator {
    @Override
    public @NotNull Runnable decorate(@NotNull Runnable runnable) {
        String schemaName = SchemaContextHolder.getSchema(); // Retrieve from ThreadLocal
        return () -> {
            try {
                SchemaContextHolder.setSchema(schemaName); // Set in the new thread
                runnable.run();
            } finally {
                SchemaContextHolder.clear(); // Clean up after execution
            }
        };
    }
}

