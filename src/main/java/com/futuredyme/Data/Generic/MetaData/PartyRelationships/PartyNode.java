package com.futuredyme.Data.Generic.MetaData.PartyRelationships;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Party.Party;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "party_graph_node")
@Audited
public class PartyNode implements ClosureNode<PartyNode, PartyRelationship> {

    @Transient
    protected final ClosureManager<PartyNode, PartyRelationship> closureManager = new ClosureManager<>(this);


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;
    @OneToMany(mappedBy = "child", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyRelationship> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "parent", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyRelationship> closuresAsParent = new ArrayList<>();


    protected PartyNode() {
    }
    public PartyNode(Party party) {
        this.party = party;
        closureManager.addRecursiveRelationship();
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    @Override
    public List<PartyRelationship> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<PartyRelationship> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<PartyRelationship> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public PartyRelationship attachToClosure(PartyNode parent, int depth) {
        return new PartyRelationship(this, parent, depth);
    }

    @Override
    public void addClosure(PartyRelationship closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(PartyNode parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<PartyRelationship> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<PartyNode> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<PartyRelationship> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<PartyRelationship> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

}