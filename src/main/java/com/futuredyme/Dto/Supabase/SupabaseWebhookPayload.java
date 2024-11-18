package com.futuredyme.Dto.Supabase;

public record SupabaseWebhookPayload<T>(
        PayloadType type,
        String table,
        String schema,
        T record,
        T oldRecord
) {
    // Factory methods for type safety
    public static <T> SupabaseWebhookPayload<T> insert(String table, String schema, T record) {
        return new SupabaseWebhookPayload<>(PayloadType.INSERT, table, schema, record, null);
    }

    public static <T> SupabaseWebhookPayload<T> update(String table, String schema, T record, T oldRecord) {
        return new SupabaseWebhookPayload<>(PayloadType.UPDATE, table, schema, record, oldRecord);
    }

    public static <T> SupabaseWebhookPayload<T> delete(String table, String schema, T oldRecord) {
        return new SupabaseWebhookPayload<>(PayloadType.DELETE, table, schema, null, oldRecord);
    }
}
