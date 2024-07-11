package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeProviderRoleTypeRequirement;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

@Entity
@Table(name = "provider_role_type")
@Audited
public class ProviderRoleType implements ClosureNode<ProviderRoleType, ProviderRoleTypeClosure>, TypeFor<ProviderRole, ProviderRoleType, ProviderRoleTypeDto>{

    @Transient
    private Integer cachedHashcode = null;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderRoleType that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        if (cachedHashcode == null)
            cachedHashcode = Objects.hashCode(id);
        return cachedHashcode;
    }

    public static final String CAMEL_CASE = "providerRoleType";
    @Transient
    private final ClosureManager<ProviderRoleType, ProviderRoleTypeClosure> closureManager = new ClosureManager<>(this, ProviderRoleTypeClosure::new);

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;


    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @OrderBy(value = "closureAttributes.depth asc")
    private List<ProviderRoleTypeClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL)
    @OrderBy(value = "closureAttributes.depth asc")
    private List<ProviderRoleTypeClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "providerRoleType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities = new ArrayList<>();

    @OneToMany(mappedBy = "providerRoleType", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkTaskTypeProviderRoleTypeRequirement> workTaskTypeProviderRoleTypeRequirements = new ArrayList<>();
    @OneToMany(mappedBy = "type")
    private Collection<ProviderRole> entities = new ArrayList<>();

    /**
     * HIBERNATE ONLY
     * */
    protected ProviderRoleType() {
    }

    public ProviderRoleType(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    @Override
    public List<ProviderRoleTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<ProviderRoleTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<ProviderRoleType, ProviderRoleTypeClosure> getClosureManager() {
        return closureManager;
    }

    public List<ProviderRoleTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public ProviderRoleTypeClosure attachToClosure(ProviderRoleType parent, int depth) {
        return new ProviderRoleTypeClosure(parent, this, depth);
    }

    public void addClosure(ProviderRoleTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(ProviderRoleType parent) {
        closureManager.attachToParent(parent);
    }

    public List<ProviderRoleTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<ProviderRoleType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<WorkTaskTypeProviderRoleTypeRequirement> getWorkTaskTypeProviderRoleTypeRequirements() {
        return workTaskTypeProviderRoleTypeRequirements;
    }

    protected void setWorkTaskTypeProviderRoleTypeRequirements(List<WorkTaskTypeProviderRoleTypeRequirement> workTaskTypeProviderRoleTypeRequirements) {
        this.workTaskTypeProviderRoleTypeRequirements = workTaskTypeProviderRoleTypeRequirements;
    }

    public List<ProviderRoleTypeWorkTaskTypeSuitability> getWorkTaskTypeProviderRoleTypeSuitabilities() {
        return workTaskTypeProviderRoleTypeSuitabilities;
    }

    protected void setWorkTaskTypeProviderRoleTypeSuitabilities(List<ProviderRoleTypeWorkTaskTypeSuitability> workTaskTypeProviderRoleTypeSuitabilities) {
        this.workTaskTypeProviderRoleTypeSuitabilities = workTaskTypeProviderRoleTypeSuitabilities;
    }

    public Collection<ProviderRole> getEntities() {
        return entities;
    }

    public void setEntities(Collection<ProviderRole> entities) {
        this.entities = entities;
    }

    @Override
    public ProviderRoleTypeDto convertToDto() {
        return new ProviderRoleTypeDto(getName(), getId());
    }
}