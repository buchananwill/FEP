ALTER TABLE work_task_type_name ADD COLUMN work_validation_type_id BIGINT REFERENCES work_validation_type(id);
ALTER TABLE work_task_type_name_aud ADD COLUMN work_validation_type_id BIGINT;

ALTER SEQUENCE delivery_validation_type_seq RENAME TO work_validation_type_seq;

CREATE TABLE work_validation_type_aud (
                                          id BIGINT,
                                          name VARCHAR,
                                        revtype SMALLINT,
                                          rev INTEGER NOT NULL REFERENCES revinfo(rev),
                                          PRIMARY KEY (id, rev)
);


CREATE OR REPLACE VIEW work_task_type_view AS
SELECT wtt.id,
       wttn.name AS task_type_name,
       kd.name   AS knowledge_domain_name,
       kd.short_code,
       kl.name   AS knowledge_level_name,
       kl.level_ordinal,
       kls.name  AS knowledge_level_series_name,
       wvt.name  AS delivery_validation_name
FROM work_task_type wtt
         JOIN work_task_type_name wttn ON wtt.name = wttn.id
         LEFT JOIN knowledge_level kl ON wtt.knowledge_level_id = kl.id
         LEFT JOIN knowledge_domain kd ON wtt.knowledge_domain_id = kd.id
         LEFT JOIN knowledge_level_series kls ON kl.knowledge_level_series_id = kls.id
         LEFT JOIN work_validation_type wvt ON wttn.work_validation_type_id = wvt.id;

ALTER TABLE work_task_type DROP COLUMN validation_type_id;

ALTER VIEW work_task_type_view RENAME COLUMN delivery_validation_name TO work_validation_type_name;