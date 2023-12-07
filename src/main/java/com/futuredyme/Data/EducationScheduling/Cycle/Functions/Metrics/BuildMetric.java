package com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics;

import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "build_metric")
public class BuildMetric {
    public UUID getId() {
        return id;
    }

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ServiceProductCycleInfinityCount> serviceProductCycleInfinityCounts = new HashSet<>();

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("nodeNumber")
    private Set<QueueTreeNode> queueTreeNodes = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = AcademicConstants.BUILDMETRIC_COLUMN_FINALSTATE_NAME, nullable = false)
    private AllocationAuction.AuctionState finalState;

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

    public AllocationAuction.AuctionState getFinalState() {
        return finalState;
    }

    public BuildMetric setFinalState(AllocationAuction.AuctionState finalState) {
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
        return this;
    }

    public Set<QueueTreeNode> getQueueTreeNodes() {
        return queueTreeNodes;
    }

    public BuildMetric setQueueTreeNodes(Set<QueueTreeNode> queueTreeNodes) {
        this.queueTreeNodes = queueTreeNodes;
        return this;
    }

    public Set<ServiceProductCycleInfinityCount> getServiceProductCycleCosts() {
        return serviceProductCycleInfinityCounts;
    }

    public BuildMetric setServiceProductCycleInfinityCounts(Set<ServiceProductCycleInfinityCount> serviceProductCycleInfinityCounts) {
        this.serviceProductCycleInfinityCounts = serviceProductCycleInfinityCounts;
        return this;
    }






    public void addServiceProductCycleInfinityCount(ServiceProductCycleInfinityCount serviceProductCycleInfinityCount) {
        serviceProductCycleInfinityCount.setBuildMetric(this);
        this.serviceProductCycleInfinityCounts.add(serviceProductCycleInfinityCount);
    }
}
