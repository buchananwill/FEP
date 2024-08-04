package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NamedEntityGraph(
        name = CycleSubspanJoin.CYCLE_SUBSPAN_JOINS_GRAPH,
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
@Table(name = "cycle_subspan_join", uniqueConstraints = {
        @UniqueConstraint(name = "uc_cycle_subspan_join", columnNames = {"cycle_subspan_id", "cycle_subspan_group_id"})
})
@Audited
public class CycleSubspanJoin implements Comparable<CycleSubspanJoin>, ItemEntityRead<CycleSubspanGroup, CycleSubspanJoin, CycleSubspan>, SelfSerializing<CycleSubspanJoin, CycleSubspanJoinDto, Long> {
    public static final String CYCLE_SUBSPAN_JOINS_GRAPH = "cycleSubspanJoinsGraph";
    public static final String CYCLE_SUBSPAN_JOIN_WITH_GROUPS_AND_SPANS_ID_ONLY = "CycleSubspanJoin.withGroupsAndSpansIdOnly";


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;
    /**
     * joinOrdinal is one-indexed. E.g. 1 of 2 is the first of a pair, and 2 of 2 is the last.
     * */
    @Column(name = "join_ordinal", nullable = false)
    private Integer joinOrdinal;

    protected CycleSubspanJoin() {
    }

    public CycleSubspanJoin(CycleSubspan cycleSubspan, CycleSubspanGroup cycleSubspanGroup) {
        validateSharedParentCycle(cycleSubspan, cycleSubspanGroup);
        this.cycleSubspan = cycleSubspan;
        this.cycleSubspanGroup = cycleSubspanGroup;
        cycleSubspanGroup.getCycleSubspanJoins().add(this);
        cycleSubspan.getCycleSubspanJoins().add(this);
        cycleSubspanGroup.onJoinsChange();
    }

    private void validateSharedParentCycle(CycleSubspan cycleSubspan, CycleSubspanGroup cycleSubspanGroup) {
        Boolean parentCyclesMatch = cycleSubspanGroup.getParentCycle().map(cycle -> cycle.equals(cycleSubspan.getParentCycle())).orElse(true);
        if (!parentCyclesMatch) throw new IllegalArgumentException("Parent cycles of every cycleSubspan in a group must match");
    }

    public Integer getJoinOrdinal() {
        return joinOrdinal;
    }

    public void setJoinOrdinal(Integer joinOrdinal) {
        this.joinOrdinal = joinOrdinal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspan, cycleSubspanGroup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoin that)) return false;
        return Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int compareTo(@NotNull CycleSubspanJoin o) {
        if (o.equals(this)) return 0;
        if (o.getCycleSubspanGroup().equals(this.cycleSubspanGroup)) return this.getCycleSubspan().compareTo(o.getCycleSubspan());
        else return (this.cycleSubspanGroup.compareTo(o.getCycleSubspanGroup()));
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    @Override
    public CycleSubspanGroup getEntityA() {
        return getCycleSubspanGroup();
    }

    @Override
    public CycleSubspan getEntityB() {
        return getCycleSubspan();
    }

    @Override
    public CycleSubspanJoinDto convertToDto() {
        return CycleSubspanJoinDto.extract(this);
    }
}
