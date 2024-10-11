package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.ui.Color;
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
@Table(name = "task_area_per_knowledge_domain")
public class TaskAreaPerKnowledgeDomain {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "task_area")
    private Integer taskArea;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Size(max = 3)
    @Column(name = "short_code", length = 3)
    private String shortCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "color_id")
    private Color color;

}