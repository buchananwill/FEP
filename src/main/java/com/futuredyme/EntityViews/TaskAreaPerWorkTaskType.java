package com.futuredyme.EntityViews;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "task_area_per_work_task_type")
public class TaskAreaPerWorkTaskType {
    @Id
    @Column(name = "id")
    private Long id;

    @Formula("""
            (SELECT wttar.work_task_type_rank FROM work_task_type_task_area_rank wttar
            where wttar.id = id)
            """)
    private Integer workTaskTypeIndex;


    @Column(name = "task_area")
    private Double taskArea;

    @Size(max = 255)
    @Column(name = "task_type_name")
    private String taskTypeName;

    @Size(max = 255)
    @Column(name = "knowledge_domain_name")
    private String knowledgeDomainName;

    @Size(max = 3)
    @Column(name = "short_code", length = 3)
    private String shortCode;

    @Size(max = 255)
    @Column(name = "knowledge_level_name")
    private String knowledgeLevelName;

    @Column(name = "level_ordinal")
    private Integer levelOrdinal;

    @Size(max = 255)
    @Column(name = "knowledge_level_series_name")
    private String knowledgeLevelSeriesName;

    @Size(max = 255)
    @Column(name = "delivery_validation_name")
    private String deliveryValidationName;

}