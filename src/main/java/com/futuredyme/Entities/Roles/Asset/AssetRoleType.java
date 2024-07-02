package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAssetRoleTypeRequirement;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "asset_role_type")
@Audited
public class AssetRoleType implements LongIdentifiable, ClosureNode<AssetRoleType, AssetRoleTypeClosure>, SelfSerializing<AssetRoleType, AssetRoleTypeDto, Long>, TypeFor<AssetRole, AssetRoleType, AssetRoleTypeDto> {

    public static final String CAMEL_CASE = "assetRoleType";
    @Transient
    private final ClosureManager<AssetRoleType, AssetRoleTypeClosure> closureManager = new ClosureManager<>(this, AssetRoleTypeClosure::new);
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "type", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<AssetRole> assetRoles = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetRoleTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<AssetRoleTypeClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "assetRoleType", orphanRemoval = true, cascade = CascadeType.REMOVE)
    private List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleWorkTaskSuitabilities = new ArrayList<>();

    @OneToMany(mappedBy = "assetRoleType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskTypeAssetRoleTypeRequirement> workTaskTypeAssetRoleTypeRequirements = new LinkedHashSet<>();

    protected AssetRoleType() {
    }

    public AssetRoleType(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public Set<WorkTaskTypeAssetRoleTypeRequirement> getWorkTaskTypeAssetRoleTypeRequirements() {
        return workTaskTypeAssetRoleTypeRequirements;
    }

    public void setWorkTaskTypeAssetRoleTypeRequirements(Set<WorkTaskTypeAssetRoleTypeRequirement> workTaskTypeAssetRoleTypeRequirements) {
        this.workTaskTypeAssetRoleTypeRequirements = workTaskTypeAssetRoleTypeRequirements;
    }

    public List<AssetRoleTypeWorkTaskTypeSuitability> getAssetRoleWorkTaskSuitabilities() {
        return assetRoleWorkTaskSuitabilities;
    }

    public List<AssetRoleTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<AssetRoleTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<AssetRoleType, AssetRoleTypeClosure> getClosureManager() {
        return closureManager;
    }

    public void setClosuresAsChild(List<AssetRoleTypeClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<AssetRoleTypeClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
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

    public Set<AssetRole> getAssetRoles() {
        return assetRoles;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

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
