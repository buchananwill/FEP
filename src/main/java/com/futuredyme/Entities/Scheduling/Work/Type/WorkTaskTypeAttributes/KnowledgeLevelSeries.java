package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;


import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;

@Entity
@Table(name = "knowledge_level_series")
@Audited
public class KnowledgeLevelSeries implements LongIdentifiable, Nameable, SelfSerializing<KnowledgeLevelSeries, KnowledgeLevelSeriesDto, Long> {

    @Column(unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;
    private String knowledgeLevelDescriptor;

    @OneToMany(mappedBy = "knowledgeLevelSeries", cascade = {CascadeType.REMOVE})
    @NotAudited
    private Collection<KnowledgeLevel> knowledgeLevels = new HashSet<>();

    @OneToMany(mappedBy = "knowledgeLevelSeries", cascade = CascadeType.ALL, orphanRemoval = true)
    @NotAudited
    private Set<UserRole> userRoles = new LinkedHashSet<>();

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    protected KnowledgeLevelSeries() {
    }

    public KnowledgeLevelSeries(String name) {
        this.name = name;
    }

    private KnowledgeLevelSeries(Builder builder) {
        setName(builder.getName());
        setKnowledgeLevelDescriptor(builder.getKnowledgeLevelDescriptor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeLevelSeries that)) return false;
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
        return "KnowledgeLevelSeries{" + "'" + name + '\'' + '}';
    }

    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    public void setKnowledgeLevelDescriptor(String knowledgeLevelDescriptor) {
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @PrePersist
    public void setGenericName() {
        if (name == null || name.isEmpty()) name = "unnamed knowledge level series";
    }



    public Collection<KnowledgeLevel> getKnowledgeLevels() {
        return knowledgeLevels;
    }

    public KnowledgeLevelSeries(String name, String knowledgeLevelDescriptor) {
        this.name = name;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    @Override
    public KnowledgeLevelSeriesDto convertToDto() {
        List<Long> knowledgeLevelIdList = getKnowledgeLevels().stream().map(KnowledgeLevel::getId).toList();
        return new KnowledgeLevelSeriesDto(
                this.getId(),
                this.getName(),
                getKnowledgeLevelDescriptor(),
                getKnowledgeLevels().stream().map(KnowledgeLevel::convertToDto).toList()
        );
    }

    public static class Builder{
        private String name = null;
        private String knowledgeLevelDescriptor;

        public Builder() {
        }



        private String getKnowledgeLevelDescriptor() {
            return knowledgeLevelDescriptor;
        }

        public Builder setKnowledgeLevelDescriptor(String knowledgeLevelDescriptor) {
            this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
            return this;
        }

        public KnowledgeLevelSeries build() {
            if (name == null) throw new IllegalArgumentException("No Name Supplied: " + this);

            KnowledgeLevelSeries knowledgeLevelSeries = new KnowledgeLevelSeries(this);




            return knowledgeLevelSeries;
        }

        private String getName() {
            return this.name;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }
    }
}
