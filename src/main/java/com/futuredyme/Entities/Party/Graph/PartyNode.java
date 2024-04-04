package com.futuredyme.Entities.Party.Graph;

import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Party.Party;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "party_graph_node")
@Audited
public class PartyNode implements ClosureNode<PartyNode, PartyNodeRelationship> {

    @Transient
    protected final ClosureManager<PartyNode, PartyNodeRelationship> closureManager = new ClosureManager<>(this, PartyNodeRelationship::new);


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;
    @OneToMany(mappedBy = "child", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyNodeRelationship> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "parent", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyNodeRelationship> closuresAsParent = new ArrayList<>();


    protected PartyNode() {
    }
    public PartyNode(Party party) {
        this.party = party;
        closureManager.addRecursiveRelationship();
        party.getPartyGraphNodes().add(this);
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
    public List<PartyNodeRelationship> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<PartyNodeRelationship> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<PartyNode, PartyNodeRelationship> getClosureManager() {
        return closureManager;
    }


    public List<PartyNodeRelationship> getAllClosures() {
        return closureManager.getAllClosures();
    }


    public PartyNodeRelationship attachToClosure(PartyNode parent, int depth) {
        return new PartyNodeRelationship(this, parent, depth);
    }


    public void addClosure(PartyNodeRelationship closure) {
        closureManager.addClosure(closure);
    }


    public void attachToParent(PartyNode parent) {
        closureManager.attachToParent(parent);
    }


    public List<PartyNodeRelationship> detachFromParents() {
        return closureManager.detachFromParents();
    }


    public Set<PartyNode> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<PartyNodeRelationship> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<PartyNodeRelationship> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

}