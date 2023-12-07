package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NamedEntityGraph(
        name = EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph"),
                @NamedAttributeNode(value = "cycleSubspan", subgraph = "cycleSubspan.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "cycleSubspanGroup.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "timeSpan", subgraph = "timeSpan.subgraph"),
                                @NamedAttributeNode(value = "parentCycle"),
                                @NamedAttributeNode(value = "zeroIndexedCycleDay"),
                        }
                ),
                @NamedSubgraph(
                        name = "timeSpan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "startTimeDivision", subgraph = "startTimeDivision.subgraph"),
                                @NamedAttributeNode(value = "endTimeDivision", subgraph = "endTimeDivision.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "startTimeDivision.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("instant")
                        }
                ),
                @NamedSubgraph(
                        name = "endTimeDivision.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("instant")
                        }
                )

        }

)
@NamedEntityGraph(
        name = CycleSubspanJoin.CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY,
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspan", subgraph = "cycleSubspan.subgraph"),
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "cycleSubspan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroup.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Entity
public class CycleSubspanJoin implements Comparable<CycleSubspanJoin>{

    public static final String CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY = "CycleSubspanJoin.withGroupsAndSpansIdOnly";
    @Id
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private CycleSubspan cycleSubspan;
    @Id
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private CycleSubspanGroup cycleSubspanGroup;

    protected CycleSubspanJoin() {
    }

    public CycleSubspanJoin(CycleSubspan cycleSubspan, CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspan = cycleSubspan;
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoin that)) return false;
        return Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspan, cycleSubspanGroup);
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }


    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    @Override
    public int compareTo(@NotNull CycleSubspanJoin o) {
        if (o.equals(this)) return 0;
        if (o.getCycleSubspanGroup().equals(this.cycleSubspanGroup)) return o.getCycleSubspan().compareTo(this.cycleSubspan);
        else return (o.getCycleSubspanGroup().compareTo(this.cycleSubspanGroup));
    }
}
