CREATE TABLE IF NOT EXISTS tenancy (
    id bigint not null primary key,
    created_at timestamptz,
    user_id uuid not null constraint auth_user_id references auth.users(id),
    schema_name varchar(63),
    active boolean,

    -- Check no duplicate assignments
    CONSTRAINT unique_user_schema UNIQUE (user_id, schema_name),

    -- Check constraint to enforce "org_" prefix
    CONSTRAINT check_schema_prefix CHECK (schema_name LIKE 'org_%')
);

CREATE SEQUENCE tenancy_id_seq INCREMENT BY 50;

CREATE UNIQUE INDEX unique_active_schema_per_user
ON tenancy (user_id)
WHERE active = true;

CREATE OR REPLACE FUNCTION check_schema_exists()
    RETURNS TRIGGER AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.schemata WHERE schema_name = NEW.schema_name) THEN
        RAISE EXCEPTION 'Schema % does not exist', NEW.schema_name;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER validate_schema_name
    BEFORE INSERT OR UPDATE ON tenancy
    FOR EACH ROW
EXECUTE FUNCTION check_schema_exists();
