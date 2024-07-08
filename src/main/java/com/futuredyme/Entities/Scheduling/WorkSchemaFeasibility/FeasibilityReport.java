package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Time.Cycle;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "feasibility_report")
public class FeasibilityReport {

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeCycleFeasibility> nodeCycleFeasibilities = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @OneToMany(mappedBy = "feasibilityReport")
    private List<TaskTypeClassificationFeasibility> taskTypeClassificationFeasibility = new ArrayList<>();

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public List<NodeCycleFeasibility> getNodeCycleFeasibilities() {
        return nodeCycleFeasibilities;
    }

    public void setNodeCycleFeasibilities(List<NodeCycleFeasibility> nodeCycleFeasibilities) {
        this.nodeCycleFeasibilities = nodeCycleFeasibilities;
    }

    public List<NodeAssignmentFeasibility> getNodeAssignmentFeasibilities() {
        return nodeAssignmentFeasibilities;
    }

    public void setNodeAssignmentFeasibilities(List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities) {
        this.nodeAssignmentFeasibilities = nodeAssignmentFeasibilities;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<TaskTypeClassificationFeasibility> getTaskTypeClassificationFeasibility() {
        return taskTypeClassificationFeasibility;
    }

}