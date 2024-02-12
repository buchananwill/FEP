package com.futuredyme.Data.Generic.Physical.Asset.State;

import com.futuredyme.Data.Generic.Physical.Asset.AssetComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import jakarta.persistence.*;

@Entity
@Table(name = "asset_component_orientation")
public class AssetComponentOrientation implements ReferencedState<AssetComponent, Vector> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private AssetComponent reference;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private AssetComponent entity;

    @Override
    public AssetComponent getEntity() {
        return entity;
    }

    @Override
    public Vector getState() {
        return orientation;
    }

    @Embedded
    private Vector orientation;

    public Vector getOrientation() {
        return orientation;
    }

    public void setOrientation(Vector orientation) {
        this.orientation = orientation;
    }



    public void setEntity(AssetComponent entity) {
        this.entity = entity;
    }

    @Override
    public AssetComponent getReference() {
        return reference;
    }

    public void setReference(AssetComponent reference) {
        this.reference = reference;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}