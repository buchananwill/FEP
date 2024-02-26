package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_project_collection")
public class SequenceSchemaCollection {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "sequenceSchemaCollection")
    private List<SequenceSchemaCollectionItem> sequenceSchemaCollectionItems = new ArrayList<>();

    public List<SequenceSchemaCollectionItem> getWorkProjectCollectionItems() {
        return sequenceSchemaCollectionItems;
    }

    public void setWorkProjectCollectionItems(List<SequenceSchemaCollectionItem> sequenceSchemaCollectionItems) {
        this.sequenceSchemaCollectionItems = sequenceSchemaCollectionItems;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}