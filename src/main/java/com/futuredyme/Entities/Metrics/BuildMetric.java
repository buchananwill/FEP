package com.futuredyme.Entities.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.GenericBuildMetric;
import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@NamedEntityGraph(
        name = BuildMetric.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "schedule"),
                @NamedAttributeNode(value = "queueTreeNodes", subgraph = "queueTreeNodes.subgraph"),
                @NamedAttributeNode(value = "finalState"),
                @NamedAttributeNode(value = "totalAllocationLoops")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "queueTreeNodes.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "nodeNumber"),
                                @NamedAttributeNode(value = "taskSize"),
                                @NamedAttributeNode(value = "degreeOfNesting"),
                                @NamedAttributeNode(value = "successCount"),
                                @NamedAttributeNode(value = "failureCount"),
                                @NamedAttributeNode(value = "workProjectSeriesNodeLinks", subgraph = "workProjectSeriesNodeLinks.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "workProjectSeriesNodeLinks.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workProjectSeries"),
                                @NamedAttributeNode(value = "outcome"),

                        }
                )
        }
)
@Entity
@Table(name = "build_metric")
public class BuildMetric implements GenericBuildMetric<WorkProjectSeriesFactory, CycleWorkerGrouping>, SelfSerializing<BuildMetric, BuildMetricDto, UUID> {

    private static final Logger logger = LoggerFactory.getLogger(BuildMetric.class);
    public static final String GRAPH = "BuildMetric.withQueueTreeNodes";
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private Set<WorkProjectSeriesMetric> workProjectSeriesMetrics = new HashSet<>();

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private Set<QueueTreeNode> queueTreeNodes = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = AcademicConstants.BUILDMETRIC_COLUMN_FINALSTATE_NAME, nullable = false)
    private Auction.AuctionState finalState;

    @Column(name = AcademicConstants.BUILDMETRIC_COLUMN_TOTALAUCTIONS_NAME, nullable = false)
    private Integer totalAllocationLoops = 0;

    public BuildMetric() {
    }

    public BuildMetric(UUID id) {
        this.id = id;
    }

    public void incrementTotalAllocationLoops() {
        totalAllocationLoops++;
    }

    public Set<WorkProjectSeriesMetric> getWorkProjectSeriesMetrics() {
        return workProjectSeriesMetrics;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BuildMetric that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    protected BuildMetric setId(UUID id) {
        this.id = id;
        return this;
    }

    @Override
    public String toString() {
        return "BuildMetric{" +
                "id=" + id +
                ", schedule=" + schedule +
                ", serviceProductSeriesMetrics=" + workProjectSeriesMetrics +
                ", queueTreeNodes=" + queueTreeNodes +
                ", finalState=" + finalState +
                ", totalAllocationLoops=" + totalAllocationLoops +
                '}';
    }

    @Override
    public BuildMetricDto convertToDto() {
        return new BuildMetricDto(
                getId(),
                getFinalState().name(),
                getTotalAllocationLoops(),
                getSchedule().getId(),
                getQueueTreeNodes().stream().sorted(Comparator.comparing(QueueTreeNode::getNodeNumber)).map(QueueTreeNode::convertToDto).toList()
        );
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
}
