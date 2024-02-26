package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import com.futuredyme.Data.Generic.MetaData.Enums.AbstractionLevel;
import com.futuredyme.Data.Generic.MetaData.CircularHierarchyException;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "work_project")
@Audited
public class WorkProject {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Enumerated
    @Column(name = "abstraction_level", nullable = false)
    private AbstractionLevel abstractionLevel = AbstractionLevel.INSTANCE;

    @Column(name = "name", length = 36)
    private String name;

    @Column(name = "description")
    private String description;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_project_type_id", nullable = false)
    private TaskSequenceSchema taskSequenceSchema;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_project_parent_id")
    private WorkProject workProjectParent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "master_parent_id", nullable = false)
    private WorkProject masterParent;
    @OneToMany(mappedBy = "workProjectParent")
    private Collection<WorkProject> workProjectChildren;
    @OneToMany(mappedBy = "workProject")
    private Collection<WorkTask> workTasks;

    protected WorkProject() {
    }

    public WorkProject(TaskSequenceSchema taskSequenceSchema, WorkProject workProjectParent) {
        setWorkProjectParent(workProjectParent);
        this.taskSequenceSchema = taskSequenceSchema;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AbstractionLevel getAbstractionLevel() {
        return abstractionLevel;
    }

    public void setAbstractionLevel(AbstractionLevel abstractionLevel) {

        this.abstractionLevel = abstractionLevel;

    }

    public WorkProject getMasterParent() {
        return masterParent;
    }

    protected void setMasterParent() {
        WorkProject workProjectParent = getWorkProjectParent();
        this.masterParent = workProjectParent == null ? this : workProjectParent.getMasterParent();
        getWorkProjectChildren().forEach(WorkProject::setMasterParent);
    }

    private void validateHierarchy(@NotNull WorkProject proposedParent) {
        Set<WorkProject> allParents = new LinkedHashSet<>();
        WorkProject currentParent = proposedParent;
        WorkProject currentChild = this;
        while (currentParent != null) {
            allParents.add(currentParent);
            if (allParents.contains(this)) {
                String parentString = currentParent.toString();
                String childString = currentChild.toString();
                StringBuilder builder = new StringBuilder();
                for (WorkProject existingParent : allParents) {
                    builder.append(String.format("\nParent: %s", existingParent));
                }
                String parentRollUp = builder.toString();
                String format = String.format("Circular hierarchy detected: {%s} is already a parent of {%s}. Complete roll up: %s", parentString, childString, parentRollUp);
                throw new CircularHierarchyException(format);
            }
            currentChild = currentParent;
            currentParent = currentParent.getWorkProjectParent();

        }

    }

    public WorkProject getWorkProjectParent() {
        return workProjectParent;
    }

    public void setWorkProjectParent(WorkProject workProjectParent) {
        if (workProjectParent != null) {
            validateHierarchy(workProjectParent);
        }
        this.workProjectParent = workProjectParent;
        setMasterParent();
    }

    public TaskSequenceSchema getWorkProjectType() {
        return taskSequenceSchema;
    }

    public void setWorkProjectType(TaskSequenceSchema taskSequenceSchema) {
        this.taskSequenceSchema = taskSequenceSchema;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Collection<WorkProject> getWorkProjectChildren() {
        return workProjectChildren;
    }

    public void setWorkProjectChildren(Collection<WorkProject> workProjectChildren) {
        this.workProjectChildren = workProjectChildren;
    }

    public Collection<WorkTask> getWorkTasks() {
        return workTasks;
    }

    public void setWorkTasks(Collection<WorkTask> workTasks) {
        this.workTasks = workTasks;
    }
}