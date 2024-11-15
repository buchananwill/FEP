CREATE TABLE init_data_type (
                                id BIGSERIAL PRIMARY KEY,
                                name VARCHAR UNIQUE NOT NULL
);

CREATE TABLE init_json_template (
                                    id BIGSERIAL PRIMARY KEY,
                                    name VARCHAR NOT NULL,
                                    content jsonb NOT NULL,
                                    data_type BIGINT REFERENCES init_data_type(id) NOT NULL,
                                    UNIQUE (name, data_type)
);

CREATE TABLE init_json_template_closure (
                                            id BIGSERIAL PRIMARY KEY,
                                            parent_id BIGINT REFERENCES init_json_template(id) NOT NULL,
                                            child_id BIGINT REFERENCES init_json_template(id) NOT NULL,
                                            depth INT,
                                            UNIQUE (parent_id, child_id),
                                            CHECK (
                                                (parent_id = child_id AND depth = 0) OR
                                                (parent_id <> child_id AND depth > 0)
                                                )
);

CREATE OR REPLACE FUNCTION ensure_self_reference()
    RETURNS TRIGGER AS $$
BEGIN
    -- Insert a self-relation if it does not already exist
    IF NOT EXISTS (
        SELECT 1
        FROM init_json_template_closure
        WHERE parent_id = NEW.id AND child_id = NEW.id
    ) THEN
        INSERT INTO init_json_template_closure (parent_id, child_id, depth)
        VALUES (NEW.id, NEW.id, 0);
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER add_self_reference
    AFTER INSERT ON init_json_template
    FOR EACH ROW
EXECUTE FUNCTION ensure_self_reference();


CREATE OR REPLACE FUNCTION check_cycle()
    RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM init_json_template_closure
        WHERE parent_id = NEW.child_id AND child_id = NEW.parent_id and depth > 0
    ) THEN
        RAISE EXCEPTION 'Cycle detected: parent_id = %, child_id = %', NEW.parent_id, NEW.child_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER prevent_cycle
    BEFORE INSERT ON init_json_template_closure
    FOR EACH ROW
EXECUTE FUNCTION check_cycle();

CREATE OR REPLACE FUNCTION check_no_duplicate_data_types_in_pathway()
    RETURNS TRIGGER AS $$
BEGIN
    -- Check for direct parent-child conflict
    IF EXISTS (
        SELECT 1
        FROM init_json_template p, init_json_template ch
        WHERE p.id = NEW.parent_id
          AND ch.id = NEW.child_id
          AND p.data_type = ch.data_type
          AND NEW.parent_id <> NEW.child_id  -- Allow recursive closures
    ) THEN
        RAISE EXCEPTION 'Duplicate data type in direct parent-child relationship: parent_id = %, child_id = %', NEW.parent_id, NEW.child_id;
    END IF;

    -- Check for ancestor conflict
    IF EXISTS (
        SELECT 1
        FROM init_json_template_closure c
                 JOIN init_json_template p ON c.parent_id = p.id
                 JOIN init_json_template ch ON NEW.child_id = ch.id
        WHERE c.child_id = NEW.parent_id  -- Traverse ancestors of the new parent
          AND c.parent_id <> c.child_id  -- Skip self-references in the closure table
          AND p.data_type = ch.data_type
    ) THEN
        RAISE EXCEPTION 'Duplicate data type in ancestor pathway: parent_id = %, child_id = %', NEW.parent_id, NEW.child_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER prevent_duplicate_data_types_in_pathway
    BEFORE INSERT ON init_json_template_closure
    FOR EACH ROW
EXECUTE FUNCTION check_no_duplicate_data_types_in_pathway();
