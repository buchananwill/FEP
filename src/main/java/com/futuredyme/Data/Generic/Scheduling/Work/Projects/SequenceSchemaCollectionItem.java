package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import jakarta.persistence.*;

@Entity
@Table(name = "sequence_schema_collection_item")
public class SequenceSchemaCollectionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "work_project_collection_id")
    private SequenceSchemaCollection sequenceSchemaCollection;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "task_sequence_schema_id", nullable = false)
    private TaskSequenceSchema taskSequenceSchema;

    public TaskSequenceSchema getTaskSequenceSchema() {
        return taskSequenceSchema;
    }

    public void setTaskSequenceSchema(TaskSequenceSchema taskSequenceSchema) {
        this.taskSequenceSchema = taskSequenceSchema;
    }

    public SequenceSchemaCollection getWorkProjectCollection() {
        return sequenceSchemaCollection;
    }

    public void setWorkProjectCollection(SequenceSchemaCollection sequenceSchemaCollection) {
        this.sequenceSchemaCollection = sequenceSchemaCollection;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}