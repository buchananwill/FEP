package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "provider_role_type")
@Audited
public class ProviderRoleType implements ClosureNode<ProviderRoleType, ProviderRoleTypeClosure>, TypeFor<ProviderRole, ProviderRoleType, ProviderRoleTypeDto>{

    @Transient
    private Integer cachedHashcode = null;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    @OneToMany(mappedBy = "providerRoleType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ResourceRequirementItem> resourceRequirementItems = new ArrayList<>();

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

    @OneToMany(mappedBy = "type")
    private Collection<ProviderRole> entities = new ArrayList<>();

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public List<ResourceRequirementItem> getResourceRequirementItems() {
        return resourceRequirementItems;
    }

    public void setResourceRequirementItems(List<ResourceRequirementItem> resourceRequirementItems) {
        this.resourceRequirementItems = resourceRequirementItems;
    }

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
        return new ProviderRoleTypeDto(getId(), getName());
    }
}