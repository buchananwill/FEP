DO $$
    DECLARE
        table_name RECORD;
    BEGIN
        FOR table_name IN
            SELECT tablename FROM pg_tables WHERE schemaname = 'your_schema_name'
            LOOP
                EXECUTE format('TRUNCATE TABLE %I.%I CASCADE', 'your_schema_name', table_name.tablename);
            END LOOP;
    END $$;
