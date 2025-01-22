package com.futuredyme.EntityViews;

import com.futuredyme.Dto.TaskSourceEntitySummaryDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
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
@Table(name = "task_source_entity_summary")
public class TaskSourceEntitySummary implements SelfSerializing<TaskSourceEntitySummary, TaskSourceEntitySummaryDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "organization_name")
    private String organizationName;

    @Size(max = 63)
    @Column(name = "work_schema_node_name", length = 63)
    private String workSchemaNodeName;

    @Size(max = 255)
    @Column(name = "knowledge_domain_name")
    private String knowledgeDomainName;

    @Size(max = 255)
    @Column(name = "knowledge_level_name")
    private String knowledgeLevelName;

    @Size(max = 255)
    @Column(name = "work_type_category")
    private String workTypeCategory;

    @Column(name = "build_metric_id")
    private Long buildMetricId;

    @Column(name = "parent_id")
    private Long parentId;

    @Override
    public TaskSourceEntitySummaryDto convertToDto() {
        return MapperProvider.getMapper(TaskSourceEntitySummaryMapper.class).toDto(this);
    }
}