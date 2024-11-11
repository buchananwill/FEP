package com.futuredyme.Entities.Party.Organization;


import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "organization_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_organization_type_name", columnNames = {"name"})
})
public class OrganizationType implements
        ClosureNode<OrganizationType, OrganizationTypeClosure>,
        SelfSerializing<OrganizationType, OrganizationTypeDto, Long>,
        TypeFor<Organization, OrganizationType, OrganizationTypeDto> {

    @Transient
    private final ClosureManager<OrganizationType, OrganizationTypeClosure> closureManager = new ClosureManager<>(this, OrganizationTypeClosure::new);

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String name = "";

    @OneToMany(mappedBy = "type", fetch = FetchType.LAZY)
    Set<Organization> entities = new HashSet<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationTypeClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationTypeClosure> closuresAsChild = new ArrayList<>();

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    protected OrganizationType() {
    }
    public OrganizationType(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }
    public OrganizationType(String name, OrganizationType parentType) {
        this.name = name;
        closureManager.addRecursiveRelationship();
        closureManager.attachToParent(parentType);
    }

    public List<OrganizationTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<OrganizationTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<OrganizationType, OrganizationTypeClosure> getClosureManager() {
        return closureManager;
    }

    public void setClosuresAsChild(List<OrganizationTypeClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<OrganizationTypeClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public List<OrganizationTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public OrganizationTypeClosure attachToClosure(OrganizationType parent, int depth) {
        return new OrganizationTypeClosure(parent, this, depth);

    }

    public void addClosure(OrganizationTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(OrganizationType parent) {
        closureManager.attachToParent(parent);
    }

    public List<OrganizationTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<OrganizationType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Set<Organization> getEntities() {
        return entities;
    }

    public Long getId() {
        return id;
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed party group type";
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrganizationType that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(name, that.getName());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @Override
    public String toString() {
        return "PartyGroupType{" +
                "'" + name + '\'' +
                '}';
    }

    @Override
    public OrganizationTypeDto convertToDto() {
        return OrganizationTypeDto.extract(this);
    }
}
