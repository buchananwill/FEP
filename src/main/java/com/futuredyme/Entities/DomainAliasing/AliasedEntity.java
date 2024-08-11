package com.futuredyme.Entities.DomainAliasing;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "aliased_entity")
public class AliasedEntity {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "generic_name", nullable = false, unique = true)
    private String genericName;

    @OneToMany(mappedBy = "aliasedEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DomainAlias> domainAliases = new LinkedHashSet<>();

    public Set<DomainAlias> getDomainAliases() {
        return domainAliases;
    }

    public void setDomainAliases(Set<DomainAlias> domainAliases) {
        this.domainAliases = domainAliases;
    }

    public String getGenericName() {
        return genericName;
    }

    public void setGenericName(String genericName) {
        this.genericName = genericName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}