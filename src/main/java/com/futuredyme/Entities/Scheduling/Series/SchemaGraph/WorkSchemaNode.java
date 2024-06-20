package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class WorkSchemaNode implements ClosureNode<WorkSchemaNode, WorkSchemaClosure> {

    @Transient
    private final ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = new ClosureManager<>(this, WorkSchemaClosure::new);

    /**
     * For HIBERNATE only.
     * */
    protected WorkSchemaNode() {
    }

    /**
     * Use this constructor
     * */
    public WorkSchemaNode(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        closureManager.addRecursiveRelationship();
    }

    @OneToOne(optional = false, orphanRemoval = true)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false, unique = true)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(mappedBy = "workSchemaNode", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Carousel carousel;

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @OneToMany(mappedBy = "parent")
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();

    public List<WorkSchemaClosure> getClosuresAsParent() {
        return closuresAsParent;
    }



    @OneToMany(mappedBy = "child")
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    public List<WorkSchemaClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<WorkSchemaNode, WorkSchemaClosure> getClosureManager() {
        return this.closureManager;
    }
}
