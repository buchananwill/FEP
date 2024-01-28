package com.futuredyme.Generic.MetaData.Types;

import jakarta.persistence.*;

@Entity
@Table(name = "asset_type_function")
public class AssetTypeFunction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "asset_type_id")
    private AssetType assetType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_process_type_id")
    private WorkProcessType workProcessType;

    public WorkProcessType getWorkProcessType() {
        return workProcessType;
    }

    public void setWorkProcessType(WorkProcessType workProcessType) {
        this.workProcessType = workProcessType;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}