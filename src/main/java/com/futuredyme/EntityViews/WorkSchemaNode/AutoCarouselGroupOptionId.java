package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@EqualsAndHashCode
public class AutoCarouselGroupOptionId {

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
