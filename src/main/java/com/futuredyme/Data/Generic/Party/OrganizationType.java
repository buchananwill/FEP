package com.futuredyme.Data.Generic.Party;


import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.MetaData.Types.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationTypeDto;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "organization_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_organization_type_name", columnNames = {"name"})
})
public class OrganizationType implements ClosureNode<OrganizationType, OrganizationTypeClosure>, SelfSerializing<OrganizationType, OrganizationTypeDto, Long> {

    @Transient
    private final ClosureManager<OrganizationType, OrganizationTypeClosure> closureManager = new ClosureManager<>(this, OrganizationTypeClosure::new);
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "organizationType", fetch = FetchType.LAZY)
    Set<Organization> organizations = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationTypeClosure> closuresAsChild = new ArrayList<>();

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

    public void setClosuresAsChild(List<OrganizationTypeClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<OrganizationTypeClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public Set<Organization> getOrganizations() {
        return organizations;
    }

    public void setOrganizations(Set<Organization> organizations) {
        this.organizations = organizations;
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
