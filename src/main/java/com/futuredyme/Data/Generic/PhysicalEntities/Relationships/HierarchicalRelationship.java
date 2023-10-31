package com.futuredyme.Data.Generic.PhysicalEntities.Relationships;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyRoleInstance;
import jakarta.persistence.*;

@Entity
public abstract class HierarchicalRelationship<T> {

    @Id
    @GeneratedValue
    private Long relationshipId;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private PartyRoleInstance manager;
    private T managedEntity;

    public HierarchicalRelationship() {
    }

    public Long getRelationshipId() {
        return relationshipId;
    }

    public void setRelationshipId(Long relationshipId) {
        this.relationshipId = relationshipId;
    }

    public PartyRoleInstance getManager() {
        return manager;
    }

    public void setManager(PartyRoleInstance manager) {
        this.manager = manager;
    }

    public T getManagedEntity() {
        return managedEntity;
    }

    public void setManagedEntity(T managedEntity) {
        this.managedEntity = managedEntity;
    }



}
