package com.futuredyme.ServiceLayers.Security;

public class SchemaContextHolder {
    private static final ThreadLocal<String> contextHolder = new ThreadLocal<>();

    public static void setSchema(String schema) {
        contextHolder.set(schema);
    }

    public static String getSchema() {
        return contextHolder.get();
    }

    public static void clear() {
        contextHolder.remove();
    }
}
