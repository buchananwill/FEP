package com.futuredyme.EntityViews.Party;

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
@Table(name = "organization_work_hierarchy")
public class OrganizationWorkHierarchy {
    @Id
    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Size(max = 255)
    @Column(name = "type_name")
    private String typeName;

    @Column(name = "parent_names", length = Integer.MAX_VALUE)
    private String parentNames;

    @Size(max = 63)
    @Column(name = "work_schema_node_name", length = 63)
    private String workSchemaNodeName;

}