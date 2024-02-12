package com.futuredyme.Data.Generic.Physical.Asset.State;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Physical.Asset.AssetComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import jakarta.persistence.*;

@Entity
@Table(name = "asset_component_attachment")
public class AssetComponentAttachment implements ReferencedState<AssetComponent, Boolean>, LongIdentifiable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_component_id", nullable = false)
    private AssetComponent entity;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private AssetComponent reference;

    @Column(name = "attached")
    private Boolean attached;

    public Boolean getAttached() {
        return attached;
    }

    public void setAttached(Boolean attached) {
        this.attached = attached;
    }

    @Override
    public AssetComponent getReference() {
        return reference;
    }

    public void setReference(AssetComponent reference) {
        this.reference = reference;
    }

    public AssetComponent getEntity() {
        return entity;
    }

    public Boolean getState() {
        return attached;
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