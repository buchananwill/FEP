package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;

@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Organization extends Party implements ClosureNode<Organization, OrganizationRelationship>, SelfSerializing<Organization, OrganizationDto> {

    public static final String ORGANIZATION = "Organization";
    @Transient
    private final ClosureManager<Organization, OrganizationRelationship> closureManager = new ClosureManager<>(this);
    @Basic
    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationRelationship> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationRelationship> closuresAsChild = new ArrayList<>();
    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @NotAudited
    private OrganizationType organizationType;

    protected Organization() {
    }

    /**
     * Use this constructor if the "membership" type already exists in the database.
     * */
    public Organization(String name, OrganizationType organizationType) {
        this.name = name;
        this.organizationType = organizationType;
        this.closureManager.addRecursiveRelationship();
    }

    /**
     * Use this constructor in a database initialisation scenario.
     * */
    public Organization(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    @Override
    public String getPartyType() {
        return ORGANIZATION;
    }

    public List<OrganizationRelationship> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<OrganizationRelationship> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<OrganizationRelationship> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public OrganizationRelationship attachToClosure(Organization parent, int depth) {
        return new OrganizationRelationship(parent, this, depth);
    }

    @Override
    public void addClosure(OrganizationRelationship closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(Organization parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<OrganizationRelationship> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<Organization> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<OrganizationRelationship> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<OrganizationRelationship> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public OrganizationType getOrganizationType() {
        return organizationType;
    }

    public Organization setOrganizationType(OrganizationType organizationType) {
        this.organizationType = organizationType;
        return this;
    }


    public String getName() {
        return name;
    }
    
    public Organization setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public OrganizationDto convertToDto() {
        return OrganizationDto.extract(this);
    }
}
