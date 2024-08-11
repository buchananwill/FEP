package com.futuredyme.Entities.DomainAliasing;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "domain_alias_set")
public class DomainAliasSet {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "domainAliasSet", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DomainAlias> domainAliases = new LinkedHashSet<>();

    public Set<DomainAlias> getDomainAliases() {
        return domainAliases;
    }

    public void setDomainAliases(Set<DomainAlias> domainAliases) {
        this.domainAliases = domainAliases;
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

}