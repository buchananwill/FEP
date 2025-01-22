CREATE VIEW work_task_cycle_subspan_assignments AS
SELECT wt.id,
       wt.cycle_subspan_group_id,
       csj.cycle_subspan_id,
       wt.work_type_id,
       wt.work_project_id,
       wp.schedule_id,
       wp.organization_id
FROM work_task wt
         JOIN cycle_subspan_join csj ON wt.cycle_subspan_group_id = csj.cycle_subspan_group_id
         JOIN work_project wp ON wt.work_project_id = wp.id;