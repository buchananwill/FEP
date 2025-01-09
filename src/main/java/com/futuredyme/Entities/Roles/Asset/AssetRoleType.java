package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.ResourceRequirementItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "asset_role_type")
@Audited
public class AssetRoleType implements LongIdentifiable, ClosureNode<AssetRoleType, AssetRoleTypeClosure>, SelfSerializing<AssetRoleType, AssetRoleTypeDto, Long>, TypeFor<AssetRole, AssetRoleType, AssetRoleTypeDto> {

    public static final String CAMEL_CASE = "assetRoleType";
    @Transient
    private final ClosureManager<AssetRoleType, AssetRoleTypeClosure> closureManager = new ClosureManager<>(this, AssetRoleTypeClosure::new);

    @Setter
    @Getter
    @Column(unique = true)
    private String name = "";

    @Getter
    @OneToMany(mappedBy = "type", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<AssetRole> assetRoles = new HashSet<>();

    @Getter
    @Setter
    @Id
    @GeneratedValue
    private Long id;

    @Setter
    @Getter
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetRoleTypeClosure> closuresAsParent = new ArrayList<>();

    @Setter
    @Getter
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetRoleTypeClosure> closuresAsChild = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "assetRoleType", orphanRemoval = true, cascade = CascadeType.REMOVE)
    private List<AssetRoleTypeWorkTypeSuitability> assetRoleWorkTypeSuitabilities = new ArrayList<>();

    @Getter
    @Setter
    @OneToMany(mappedBy = "assetRoleType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ResourceRequirementItem> resourceRequirementItems = new ArrayList<>();

    protected AssetRoleType() {
    }

    public AssetRoleType(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    @Override
    public ClosureManager<AssetRoleType, AssetRoleTypeClosure> getClosureManager() {
        return closureManager;
    }

    public List<AssetRoleTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public AssetRoleTypeClosure attachToClosure(AssetRoleType parent, int depth) {
        return new AssetRoleTypeClosure(parent, this, depth);
    }

    public void addClosure(AssetRoleTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(AssetRoleType parent) {
        closureManager.attachToParent(parent);
    }

    public List<AssetRoleTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<AssetRoleType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed role type";
    }

    @Override
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "AssetRoleType{" +
                "'" + name + '\'' +
                '}';
    }

    @Override
    public AssetRoleTypeDto convertToDto() {
        return AssetRoleTypeDto.extract(this);
    }

    @Override
    public Collection<AssetRole> getEntities() {
        return getAssetRoles();
    }
}
