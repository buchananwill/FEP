package com.futuredyme.EntityViews.WorkSchemaNode;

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
public class WorkTypeViewId implements Serializable {
    private static final long serialVersionUID = -5957713839110503671L;
    @Size(max = 255)
    @Column(name = "work_type_category")
    private String workTypeCategory;

    @Size(max = 255)
    @Column(name = "knowledge_domain_name")
    private String knowledgeDomainName;

    @Size(max = 255)
    @Column(name = "knowledge_level_name")
    private String knowledgeLevelName;

    public WorkTypeViewId(String workTypeCategory, String knowledgeDomainName, String knowledgeLevelName) {
        this.workTypeCategory = workTypeCategory;
        this.knowledgeDomainName = knowledgeDomainName;
        this.knowledgeLevelName = knowledgeLevelName;
    }

    public WorkTypeViewId() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTypeViewId entity = (WorkTypeViewId) o;
        return Objects.equals(this.knowledgeLevelName, entity.knowledgeLevelName) &&
                Objects.equals(this.knowledgeDomainName, entity.knowledgeDomainName) &&
                Objects.equals(this.workTypeCategory, entity.workTypeCategory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeLevelName, knowledgeDomainName, workTypeCategory);
    }

}