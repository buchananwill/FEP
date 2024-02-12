package com.futuredyme.Data.Generic.Physical.Asset.State;

import com.futuredyme.Data.Generic.Physical.Asset.AssetComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import jakarta.persistence.*;

@Entity
@Table(name = "asset_component_displacement")
public class AssetComponentDisplacement implements ReferencedState<AssetComponent, Vector>{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    private Vector vector;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "child_id")
    private AssetComponent entity;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "parent_id")
    private AssetComponent reference;


    public AssetComponent getReference() {
        return reference;
    }

    public void setReference(AssetComponent reference) {
        this.reference = reference;
    }

    public AssetComponent getEntity() {
        return entity;
    }

    @Override
    public Vector getState() {
        return vector;
    }

    public void setEntity(AssetComponent entity) {
        this.entity = entity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}