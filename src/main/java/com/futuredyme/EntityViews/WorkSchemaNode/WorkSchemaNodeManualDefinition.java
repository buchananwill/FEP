package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "work_schema_node_manual_definitions")
public class WorkSchemaNodeManualDefinition {

    @Id
    @Size(max = 63)
    @Column(name = "name", length = 63)
    private String name;

    @Column(name = "children_as", columnDefinition = "children_collection_type")
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private ChildrenCollectionType childrenAs;

    @Column(name = "dominance_factor")
    private Float dominanceFactor;

    @Column(name = "priority")
    private Float priority;

    @Embedded
    private WorkProjectSeriesSchemaSummaryId workProjectSeriesSchemaSummary;

    @Size(max = 63)
    @Column(name = "parent_node_name", length = 63)
    private String parentNodeName;

    @Enumerated(EnumType.STRING)
    @Column(name = "auto")
    private AutoNodeType auto;

}