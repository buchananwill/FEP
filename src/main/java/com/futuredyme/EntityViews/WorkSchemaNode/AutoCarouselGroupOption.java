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
@Table(name = "auto_carousel_group_options", schema = "org_example")
public class AutoCarouselGroupOption {

    @Id
    @Size(max = 255)
    @Column(name = "carousel_group_name")
    private String carouselGroupName;

    @Size(max = 255)
    @Column(name = "task_type_name")
    private String taskTypeName;

    @Size(max = 255)
    @Column(name = "knowledge_domain_name")
    private String knowledgeDomainName;

    @Size(max = 255)
    @Column(name = "knowledge_level_name")
    private String knowledgeLevelName;

    @Column(name = "allocation_list", length = Integer.MAX_VALUE)
    private String allocationList;

}