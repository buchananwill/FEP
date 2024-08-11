package com.futuredyme.Entities.DomainAliasing;

import jakarta.persistence.*;

@Entity
@Table(name = "domain_alias", uniqueConstraints = {
        @UniqueConstraint(name = "uc_domain_alias", columnNames = {"domain_alias_set_id", "alias"}),
        @UniqueConstraint(name = "uc_domain_aliased_entity", columnNames = {"domain_alias_set_id", "aliased_entity_id"})
})
public class DomainAlias {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "domain_alias_set_id", nullable = false)
    private DomainAliasSet domainAliasSet;

    @Column(name = "alias", nullable = false)
    private String alias;
    @ManyToOne(optional = false)

    @JoinColumn(name = "aliased_entity_id", nullable = false)
    private AliasedEntity aliasedEntity;

    public DomainAliasSet getDomainAliasSet() {
        return domainAliasSet;
    }

    public void setDomainAliasSet(DomainAliasSet domainAliasSet) {
        this.domainAliasSet = domainAliasSet;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public AliasedEntity getAliasedEntity() {
        return aliasedEntity;
    }

    public void setAliasedEntity(AliasedEntity aliasedEntity) {
        this.aliasedEntity = aliasedEntity;
    }
}