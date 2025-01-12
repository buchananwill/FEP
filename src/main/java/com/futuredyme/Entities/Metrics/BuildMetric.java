package com.futuredyme.Entities.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.GenericBuildMetric;
import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@NamedEntityGraph(
        name = BuildMetric.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "schedule"),
                @NamedAttributeNode(value = "queueTreeNodes", subgraph = "queueTreeNodes.subgraph"),
                @NamedAttributeNode(value = "finalState"),
                @NamedAttributeNode(value = "totalNodeSteps")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "queueTreeNodes.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "nodeNumber"),
                                @NamedAttributeNode(value = "successCount"),
                                @NamedAttributeNode(value = "failureCount"),
                        }
                )
        }
)
@Entity
@Table(name = "build_metric")
@Getter
public class BuildMetric implements GenericBuildMetric<WorkProjectSeriesFactory, CycleWorkerGrouping>, SelfSerializing<BuildMetric, BuildMetricDto, Long> {

    public static final String GRAPH = "BuildMetric.withQueueTreeNodes";
    private static final Logger logger = LoggerFactory.getLogger(BuildMetric.class);
    @Id
    private Long id;

    @Setter
    @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
    @MapsId
    private Schedule schedule;

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<TaskSourceCycleSubspanGroupMetric> taskSourceCycleSubspanGroupMetrics = new HashSet<>();

    @OneToMany(mappedBy = "buildMetric", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<QueueTreeNode> queueTreeNodes = new HashSet<>();

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "final_state", nullable = false)
    private Auction.AuctionState finalState;

    @Setter
    @Column(name = "total_node_steps", nullable = false)
    private Integer totalNodeSteps = 0;

    @NotNull
    @Column(name = "queue_progress", nullable = false)
    @Setter
    private byte[] queueProgress;

    public BuildMetric() {
    }

    public Set<TaskSourceCycleSubspanGroupMetric> getWorkProjectSeriesMetrics() {
        return taskSourceCycleSubspanGroupMetrics;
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

    @Override
    public String toString() {
        return "BuildMetric{" +
                "id=" + id +
                ", schedule=" + schedule +
                ", serviceProductSeriesMetrics=" + taskSourceCycleSubspanGroupMetrics +
                ", queueTreeNodes=" + queueTreeNodes +
                ", finalState=" + finalState +
                ", totalAllocationLoops=" + totalNodeSteps +
                '}';
    }

    @Override
    public BuildMetricDto convertToDto() {
        return new BuildMetricDto(
                getId(),
                getFinalState().name(),
                getTotalNodeSteps(),
                getSchedule().getId(),
                getQueueTreeNodes().stream().sorted(Comparator.comparing(QueueTreeNode::getNodeNumber)).map(QueueTreeNode::convertToDto).toList()
        );
    }

    public QueueTreeNode addNode(Integer nodeNumber, SuccessFailureExtractor successFailureExtractor) {
        QueueTreeNode queueTreeNode = new QueueTreeNode(nodeNumber, this, successFailureExtractor);
        this.queueTreeNodes.add(queueTreeNode);
        return queueTreeNode;
    }

    public List<Integer> getQueueProgressList() {
        return Optional.ofNullable(queueProgress).map(IntegerListSerializer::deserializeList).orElse(Collections.emptyList());
    }

}
