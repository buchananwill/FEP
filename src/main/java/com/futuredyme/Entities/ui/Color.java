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
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTypeCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Entity
@Table(name = "color")
@Audited
public class Color implements SelfSerializing<Color, ColorDto, Long>, HasColor, HasColorSettable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @Setter
    @Embedded
    private ColorEmbeddable colorEmbeddable = new ColorEmbeddable();
    @Column(name = "name", length = 63)
    private String name;

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeDomain> knowledgeDomains = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<ProviderRole> providerRoles = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<AssetRole> assetRoles = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<UserRole> userRoles = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<UserRoleType> userRoleTypes = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<ProviderRoleType> providerRoleTypes = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<Party> parties = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<OrganizationType> organizationTypes = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeLevel> knowledgeLevels = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<KnowledgeLevelSeries> knowledgeLevelSeries = new LinkedHashSet<>();

    @Setter
    @OneToMany(mappedBy = "color", orphanRemoval = true, fetch = FetchType.LAZY)
    @NotAudited
    private Set<WorkTypeCategory> workTypeCategories = new LinkedHashSet<>();

    public Color() {

    }

    public Color(ColorDto colorDto) {
        setAll(colorDto);
        this.setName(colorDto.getName());
    }

    public Color(HasColor colorDto) {
        setAll(colorDto);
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