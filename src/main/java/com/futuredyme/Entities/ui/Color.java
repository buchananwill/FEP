package com.futuredyme.Entities.ui;

import com.futuredyme.Dto.Generic.Primary.ColorDto;
import com.futuredyme.Entities.Interfaces.HasColor;
import com.futuredyme.Entities.Interfaces.HasColorSettable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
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
import org.hibernate.envers.NotAudited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "color")
@Audited
public class Color implements SelfSerializing<Color, ColorDto, Long>, HasColor, HasColorSettable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @Embedded
    private ColorEmbeddable colorEmbeddable = new ColorEmbeddable();
    @Column(name = "name", length = 63)
    private String name;
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeDomain> knowledgeDomains = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<ProviderRole> providerRoles = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<AssetRole> assetRoles = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<UserRole> userRoles = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<UserRoleType> userRoleTypes = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<ProviderRoleType> providerRoleTypes = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<Party> parties = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<OrganizationType> organizationTypes = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeLevel> knowledgeLevels = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeLevelSeries> knowledgeLevelSeries = new LinkedHashSet<>();
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<WorkTaskTypeName> workTaskTypeNames = new LinkedHashSet<>();

    public Color() {

    }

    public Color(ColorDto colorDto) {
        setAll(colorDto);
        this.setName(colorDto.getName());
    }

    public Color(HasColor colorDto) {
        setAll(colorDto);
    }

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

    public Color setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id * 31);
        else return colorEmbeddable.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Color color)) return false;
        if (color.getId() != null && this.getId() != null) return getId().equals(color.getId());
        else return Objects.equals(getColorEmbeddable(), color.getColorEmbeddable());
    }

    public Long getId() {
        return id;
    }

    public ColorEmbeddable getColorEmbeddable() {
        return colorEmbeddable;
    }

    public void setColorEmbeddable(ColorEmbeddable colorEmbeddable) {
        this.colorEmbeddable = colorEmbeddable;
    }

    @Override
    public ColorDto convertToDto() {
        return ColorDto.extract(this);
    }

    @Override
    public short getRed() {
        return colorEmbeddable.getRed();
    }

    @Override
    public Color setRed(short red) {
        colorEmbeddable.setRed(red);
        return this;
    }

    @Override
    public Color setRed(HasColor otherColor) {
        colorEmbeddable.setRed(otherColor);
        return this;
    }

    @Override
    public short getGreen() {
        return colorEmbeddable.getGreen();
    }

    @Override
    public Color setGreen(short green) {
        colorEmbeddable.setGreen(green);
        return this;
    }

    @Override
    public Color setGreen(HasColor otherColor) {
        colorEmbeddable.setGreen(otherColor);
        return this;
    }

    @Override
    public short getBlue() {
        return colorEmbeddable.getBlue();
    }

    @Override
    public Color setBlue(short blue) {
        colorEmbeddable.setBlue(blue);
        return this;
    }

    @Override
    public Color setBlue(HasColor otherColor) {
        colorEmbeddable.setBlue(otherColor);
        return this;
    }

    @Override
    public short getAlpha() {
        return colorEmbeddable.getAlpha();
    }

    @Override
    public Color setAlpha(short alpha) {
        colorEmbeddable.setAlpha(alpha);
        return this;
    }

    @Override
    public Color setAll(HasColor otherColor) {
        colorEmbeddable.setAll(otherColor);
        return this;
    }

    @Override
    public Color setAlpha(HasColor otherColor) {
        colorEmbeddable.setAlpha(otherColor);
        return this;
    }



}