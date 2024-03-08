package com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.GenericBuildMetric;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Entity
@Table(name = "build_metric")
public class BuildMetric implements GenericBuildMetric<CycleFactory, CycleWorkerGrouping> {

    private static final Logger logger = LoggerFactory.getLogger(BuildMetric.class);

    public UUID getId() {
        return id;
    }

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<WorkProjectSeriesMetric> serviceProductSeriesMetrics = new HashSet<>();

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("nodeNumber")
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
            for (WorkProjectSeriesMetric serviceProductSeriesMetric : serviceProductSeriesMetrics) {
                serviceProductSeriesMetric.getServiceProductCycle().setScheduleAllProducts(schedule);
            }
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

    public Set<WorkProjectSeriesMetric> getServiceProductCycleCosts() {
        return serviceProductSeriesMetrics;
    }

    public BuildMetric setServiceProductCycleInfinityCounts(Set<WorkProjectSeriesMetric> serviceProductSeriesMetrics) {
        this.serviceProductSeriesMetrics = serviceProductSeriesMetrics;
        return this;
    }






    public void addServiceProductCycleInfinityCount(WorkProjectSeriesMetric serviceProductSeriesMetric) {
        serviceProductSeriesMetric.setBuildMetric(this);
        this.serviceProductSeriesMetrics.add(serviceProductSeriesMetric);
    }
}
