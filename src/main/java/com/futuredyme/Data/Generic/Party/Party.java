package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManagerWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable, ClosureNode<Party, PartyRelationship> {
    @Transient
    protected final ClosureManager<Party, PartyRelationship> closureManager = new ClosureManager<>(this);

    @Id
    @GeneratedValue
    protected Long id;
    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "child", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyRelationship> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "parent", cascade = {CascadeType.ALL})
    @OrderBy("depth ASC ")
    private List<PartyRelationship> closuresAsParent = new ArrayList<>();

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Party party)) return false;
        return Objects.equals(id, party.getId());
    }

    public Long getId() {
        return id;
    }

    public abstract String getPartyType();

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
    public PartyRelationship attachToClosure(Party parent, int depth) {
        return new PartyRelationship(this, parent, depth);
    }

    @Override
    public void addClosure(PartyRelationship closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(Party parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<PartyRelationship> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<Party> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<PartyRelationship> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<PartyRelationship> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }
}
