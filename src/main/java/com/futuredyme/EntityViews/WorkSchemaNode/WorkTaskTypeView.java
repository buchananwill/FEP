package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.*;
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
@Table(name = "work_task_type_view", schema = "org_example")
public class WorkTaskTypeView {


    @EmbeddedId
    private WorkTaskTypeViewId id;

    @Column(name = "id")
    private Long workTypeTypeId;

    @Size(max = 3)
    @Column(name = "short_code", length = 3)
    private String shortCode;

    @Column(name = "level_ordinal")
    private Integer levelOrdinal;

    @Size(max = 255)
    @Column(name = "knowledge_level_series_name")
    private String knowledgeLevelSeriesName;

    @Size(max = 255)
    @Column(name = "work_validation_type_name")
    private String workValidationTypeName;

}