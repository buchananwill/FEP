package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "knowledge_domains_with_parent_and_rgb", schema = "org_example")
public class KnowledgeDomainsWithParentAndRgb {
    @Id
    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Size(max = 3)
    @Column(name = "short_code", length = 3)
    private String shortCode;

    @Size(max = 255)
    @Column(name = "parent_knowledge_domain")
    private String parentKnowledgeDomain;

    @Column(name = "css_rgb", length = Integer.MAX_VALUE)
    private String cssRgb;

}