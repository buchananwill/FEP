package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class PersonProviderSuitabilitySummaryId implements Serializable {
    private static final long serialVersionUID = 3736467481200397643L;
    @Size(max = 255)
    @Column(name = "first_name")
    private String firstName;

    @Size(max = 255)
    @Column(name = "last_name")
    private String lastName;

    @Size(max = 255)
    @Column(name = "provider_role_type_name")
    private String providerRoleTypeName;

    @Size(max = 255)
    @Column(name = "work_type_category")
    private String workTypeCategory;

    @Size(max = 255)
    @Column(name = "knowledge_domain_name")
    private String knowledgeDomainName;

    @Size(max = 255)
    @Column(name = "knowledge_level_name")
    private String knowledgeLevelName;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        PersonProviderSuitabilitySummaryId entity = (PersonProviderSuitabilitySummaryId) o;
        return Objects.equals(this.firstName, entity.firstName) &&
                Objects.equals(this.lastName, entity.lastName) &&
                Objects.equals(this.knowledgeLevelName, entity.knowledgeLevelName) &&
                Objects.equals(this.knowledgeDomainName, entity.knowledgeDomainName) &&
                Objects.equals(this.workTypeCategory, entity.workTypeCategory) &&
                Objects.equals(this.providerRoleTypeName, entity.providerRoleTypeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, knowledgeLevelName, knowledgeDomainName, workTypeCategory, providerRoleTypeName);
    }

}