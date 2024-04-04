package com.futuredyme.Entities.Physical.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

/**
 * All fields are intended to be immutable after the object is initially constructed (see equals and hashcode).
 * */
@Entity
@Table(name = "asset_type", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "is_moveable"})
})
@Audited
public class AssetType implements ClosureNode<AssetType, AssetTypeClosure>, TypeFor<Asset, AssetType, AssetTypeDto>, SelfSerializing<AssetType, AssetTypeDto, Long> {

    @Transient
    private final ClosureManager<AssetType, AssetTypeClosure> closureManager = new ClosureManager<>(this, AssetTypeClosure::new);

    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "name", unique = true)
    private String name;

    @Column(name = "is_moveable")
    private boolean isMoveable = true;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetTypeClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "type", cascade = CascadeType.REMOVE)
    private Collection<Asset> entities = new ArrayList<>();



    protected AssetType() {
    }

    public AssetType(String name, Boolean isMoveable) {
        this.name = name;
        this.isMoveable = isMoveable;
        closureManager.addRecursiveRelationship();
    }

    public List<AssetTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<AssetTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<AssetType, AssetTypeClosure> getClosureManager() {
        return closureManager;
    }


    public List<AssetTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }


    public AssetTypeClosure attachToClosure(AssetType parent, int depth) {
        return new AssetTypeClosure(parent, this, depth);
    }


    public void addClosure(AssetTypeClosure closure) {
        closureManager.addClosure(closure);
    }


    public void attachToParent(AssetType parent) {
        closureManager.attachToParent(parent);
    }


    public List<AssetTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }


    public Set<AssetType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<AssetTypeClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<AssetTypeClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public void setConsumable(Boolean consumable) {
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(name, isMoveable);

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetType assetType)) return false;
        if (id != null && assetType.id != null) return Objects.equals(id, assetType.getId());
        else return (name.equals(assetType.getName())) && isMoveable == assetType.getMoveable();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getMoveable() {
        return isMoveable;
    }

    public void setMoveable(Boolean moveable) {
        isMoveable = moveable;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Type{" +
                "'" + name + '\'' +
                '}';
    }

    @Override
    public Collection<Asset> getEntities() {
        return entities;
    }

    @Override
    public AssetTypeDto convertToDto() {
        return new AssetTypeDto(getId(), getName(), getMoveable());
    }
}
