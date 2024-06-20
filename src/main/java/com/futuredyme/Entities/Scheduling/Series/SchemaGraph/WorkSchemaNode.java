package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
public class WorkSchemaNode implements ClosureNode<WorkSchemaNode, WorkSchemaClosure> {

    @Transient
    private final ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = new ClosureManager<>(this, WorkSchemaClosure::new);
    @OneToOne(orphanRemoval = true)
    @JoinColumn(name = "work_project_series_schema_id", unique = true)
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @OneToOne(mappedBy = "workSchemaNode", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Carousel carousel;

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "carousel_group_id")
    private CarouselGroup carouselGroup;

    @OneToOne(orphanRemoval = true)
    @JoinColumn(name = "work_schema_list_id")
    private WorkSchemaList workSchemaList;

    @OneToMany(mappedBy = "parent")
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child")
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workSchemaNode")
    private List<WorkSchemaNodeAssignment> workSchemaNodeAssignment = new ArrayList<>();

    public WorkSchemaList getWorkSchemaList() {
        return workSchemaList;
    }

    public void setWorkSchemaList(WorkSchemaList workSchemaList) {
        this.workSchemaList = workSchemaList;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        this.carouselGroup = carouselGroup;
    }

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

    public List<WorkSchemaClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<WorkSchemaClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<WorkSchemaNode, WorkSchemaClosure> getClosureManager() {
        return this.closureManager;
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        this.carousel = carousel;
    }

    public List<WorkSchemaNodeAssignment> getWorkSchemaNodeAssignments() {
        return workSchemaNodeAssignment;
    }


}
