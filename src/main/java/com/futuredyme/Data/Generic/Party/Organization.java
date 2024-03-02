package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Organization extends Party implements ClosureNode<Organization, OrganizationRelationship> {

    public static final String ORGANIZATION = "Organization";

    @Basic
    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationRelationship> organizationRelationships = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<OrganizationRelationship> closuresAs = new ArrayList<>();

    @Override
    public String getPartyType() {
        return ORGANIZATION;
    }

    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @NotAudited
    private OrganizationType organizationType;

    public List<OrganizationRelationship> getClosuresAs() {
        return closuresAs;
    }

    public void setClosuresAs(List<OrganizationRelationship> closuresAs) {
        this.closuresAs = closuresAs;
    }

    public List<OrganizationRelationship> getOrganizationRelationships() {
        return organizationRelationships;
    }

    public void setOrganizationRelationships(List<OrganizationRelationship> organizationRelationships) {
        this.organizationRelationships = organizationRelationships;
    }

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
}
