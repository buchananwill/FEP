CREATE OR REPLACE FUNCTION set_default_name()
    RETURNS TRIGGER AS $$
BEGIN
    IF NEW.name IS NULL THEN
        NEW.name := 'work_schema_node_' || NEW.id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_set_default_name
    BEFORE INSERT ON work_schema_node
    FOR EACH ROW
EXECUTE FUNCTION set_default_name();
