package com.futuredyme.Entities.Metrics;

import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.GenericBuildMetric;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Entity
@Table(name = "build_metric")
public class BuildMetric implements GenericBuildMetric<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private static final Logger logger = LoggerFactory.getLogger(BuildMetric.class);

    public UUID getId() {
        return id;
    }

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<WorkProjectSeriesMetric> serviceProductSeriesMetrics = new HashSet<>();

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<QueueTreeNode> queueTreeNodes = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = AcademicConstants.BUILDMETRIC_COLUMN_FINALSTATE_NAME, nullable = false)
    private Auction.AuctionState finalState;

    @Column(name = AcademicConstants.BUILDMETRIC_COLUMN_TOTALAUCTIONS_NAME, nullable = false)
    private Integer totalAllocationLoops = 0;

    protected BuildMetric setId(UUID id) {
        this.id = id;
        return this;
    }

    public BuildMetric() {
    }

    public BuildMetric(UUID id) {
        this.id = id;
    }

    public Auction.AuctionState getFinalState() {
        return finalState;
    }

    public BuildMetric setFinalState(Auction.AuctionState finalState) {
        this.finalState = finalState;
        return this;
    }

    public Integer getTotalAllocationLoops() {
        return totalAllocationLoops;
    }

    protected BuildMetric setTotalAllocationLoops(Integer totalAllocationLoops) {
        this.totalAllocationLoops = totalAllocationLoops;
        return this;
    }

    public void incrementTotalAllocationLoops() {
        totalAllocationLoops++;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public BuildMetric setSchedule(Schedule schedule) {
        this.schedule = schedule;
        if (finalState == Auction.AuctionState.TREE_FAILURE) {
//            for (WorkProjectSeriesMetric serviceProductSeriesMetric : serviceProductSeriesMetrics) {
////                serviceProductSeriesMetric.getWorkProjectSeries().setScheduleAllWorkTaskSeries(schedule);
//            }
        }
        return this;
    }

    public Set<QueueTreeNode> getQueueTreeNodes() {
        return queueTreeNodes;
    }

    public BuildMetric setQueueTreeNodes(Set<QueueTreeNode> queueTreeNodes) {
        this.queueTreeNodes = queueTreeNodes;
        return this;
    }

    public Set<WorkProjectSeriesMetric> getWorkProjectSeriesMetrics() {
        return serviceProductSeriesMetrics;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BuildMetric that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "BuildMetric{" +
                "id=" + id +
                ", schedule=" + schedule +
                ", serviceProductSeriesMetrics=" + serviceProductSeriesMetrics +
                ", queueTreeNodes=" + queueTreeNodes +
                ", finalState=" + finalState +
                ", totalAllocationLoops=" + totalAllocationLoops +
                '}';
    }
}
