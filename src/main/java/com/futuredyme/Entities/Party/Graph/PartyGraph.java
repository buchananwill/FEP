package com.futuredyme.Entities.Party.Graph;

import com.futuredyme.Entities.Closures.FepGraph;
import jakarta.persistence.*;

@Entity
@Table(name = "party_graph")
public class PartyGraph implements FepGraph<PartyNode, PartyNodeRelationship> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, orphanRemoval = true)
    @JoinColumn(name = "representative_node_id", nullable = false)
    private PartyNode representativeNode;

    @Column(name = "graph_name", unique = true)
    private String graphName;

    public String getGraphName() {
        return graphName;
    }

    public void setGraphName(String graphName) {
        this.graphName = graphName;
    }

    @Override
    public PartyNode getRepresentativeNode() {
        return representativeNode;
    }

    public void setRepresentativeNode(PartyNode representativeNode) {
        this.representativeNode = representativeNode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public PartyNode getRoot() {
        return getRepresentativeNode().closureManager.findLocalRoot();
    }



    @Override
    public String getName() {
        return null;
    }
}