package com.futuredyme.Entities.ui;

import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "color")
@Audited
public class Color {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @Embedded
    private ColorEmbeddable colorEmbeddable;

    @Column(name = "name", length = 63)
    private String name;

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<KnowledgeDomain> knowledgeDomains = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<ProviderRole> providerRoles = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<AssetRole> assetRoles = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<UserRole> userRoles = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<UserRoleType> userRoleTypes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<ProviderRoleType> providerRoleTypes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<Party> parties = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<OrganizationType> organizationTypes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<KnowledgeLevel> knowledgeLevels = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<KnowledgeLevelSeries> knowledgeLevelSeries = new LinkedHashSet<>();

    @OneToMany(mappedBy = "color", orphanRemoval = true)
    private Set<WorkTaskTypeName> workTaskTypeNames = new LinkedHashSet<>();

    public Set<WorkTaskTypeName> getWorkTaskTypeNames() {
        return workTaskTypeNames;
    }

    public void setWorkTaskTypeNames(Set<WorkTaskTypeName> workTaskTypeNames) {
        this.workTaskTypeNames = workTaskTypeNames;
    }

    public Set<KnowledgeLevelSeries> getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    public void setKnowledgeLevelSeries(Set<KnowledgeLevelSeries> knowledgeLevelSeries) {
        this.knowledgeLevelSeries = knowledgeLevelSeries;
    }

    public Set<KnowledgeLevel> getKnowledgeLevels() {
        return knowledgeLevels;
    }

    public void setKnowledgeLevels(Set<KnowledgeLevel> knowledgeLevels) {
        this.knowledgeLevels = knowledgeLevels;
    }

    public Set<OrganizationType> getOrganizationTypes() {
        return organizationTypes;
    }

    public void setOrganizationTypes(Set<OrganizationType> organizationTypes) {
        this.organizationTypes = organizationTypes;
    }

    public Set<Party> getParties() {
        return parties;
    }

    public void setParties(Set<Party> parties) {
        this.parties = parties;
    }

    public Set<ProviderRoleType> getProviderRoleTypes() {
        return providerRoleTypes;
    }

    public void setProviderRoleTypes(Set<ProviderRoleType> providerRoleTypes) {
        this.providerRoleTypes = providerRoleTypes;
    }

    public Set<UserRoleType> getUserRoleTypes() {
        return userRoleTypes;
    }

    public void setUserRoleTypes(Set<UserRoleType> userRoleTypes) {
        this.userRoleTypes = userRoleTypes;
    }

    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    public void setUserRoles(Set<UserRole> userRoles) {
        this.userRoles = userRoles;
    }

    public Set<AssetRole> getAssetRoles() {
        return assetRoles;
    }

    public void setAssetRoles(Set<AssetRole> assetRoles) {
        this.assetRoles = assetRoles;
    }

    public Set<ProviderRole> getProviderRoles() {
        return providerRoles;
    }

    public void setProviderRoles(Set<ProviderRole> providerRoles) {
        this.providerRoles = providerRoles;
    }

    public Set<KnowledgeDomain> getKnowledgeDomains() {
        return knowledgeDomains;
    }

    public void setKnowledgeDomains(Set<KnowledgeDomain> knowledgeDomains) {
        this.knowledgeDomains = knowledgeDomains;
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

    @Override
    public int hashCode() {
        return Objects.hash(id * 31);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Color color)) return false;
        if (color.getId() != null && this.getId() != null) return getId().equals(color.getId());
        else return Objects.equals(getColorEmbeddable(), color.getColorEmbeddable());
    }

    public ColorEmbeddable getColorEmbeddable() {
        return colorEmbeddable;
    }

    public void setColorEmbeddable(ColorEmbeddable colorEmbeddable) {
        this.colorEmbeddable = colorEmbeddable;
    }
}