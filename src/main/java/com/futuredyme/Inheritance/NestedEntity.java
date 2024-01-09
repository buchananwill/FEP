package com.futuredyme.Inheritance;

import jakarta.persistence.*;

@NamedEntityGraph(
        name = NestedEntity.FULL_FETCH,
        attributeNodes = {
                @NamedAttributeNode(value = "firstNesting", subgraph = "firstNesting.subgraph"),
                @NamedAttributeNode(value = "secondNesting", subgraph = "secondNesting.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "firstNesting.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("subEntityWithDouble"),
                                @NamedAttributeNode("subEntityWithString")
                        }
                ),
                @NamedSubgraph(
                        name = "secondNesting.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("subEntityWithDouble"),
                                @NamedAttributeNode("subEntityWithString")
                        }
                )
        }
)
@Entity
public class NestedEntity {
    public static final String FULL_FETCH = "NestedEntity.fullFetch";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "first_nesting_id", nullable = false)
    private ReferencingEachSubEntity firstNesting;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "second_nesting_id", nullable = false)
    private ReferencingEachSubEntity secondNesting;

    public NestedEntity(ReferencingEachSubEntity referencingEachSubEntity1, ReferencingEachSubEntity referencingEachSubEntity2) {
        firstNesting = referencingEachSubEntity1;
        secondNesting = referencingEachSubEntity2;
    }

    protected NestedEntity() {
    }

    public ReferencingEachSubEntity getSecondNesting() {
        return secondNesting;
    }

    public void setSecondNesting(ReferencingEachSubEntity secondNesting) {
        this.secondNesting = secondNesting;
    }

    public ReferencingEachSubEntity getFirstNesting() {
        return firstNesting;
    }

    public void setFirstNesting(ReferencingEachSubEntity firstNesting) {
        this.firstNesting = firstNesting;
    }

    public Long getId() {
        return id;
    }
}
