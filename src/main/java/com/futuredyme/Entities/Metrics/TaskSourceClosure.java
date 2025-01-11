package com.futuredyme.Entities.Metrics;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "task_source_closure", schema = "org_some_data")
public class TaskSourceClosure {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "task_source_closure_id_gen")
    @SequenceGenerator(name = "task_source_closure_id_gen", sequenceName = "task_source_closure_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private TaskSourceEntity parent;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private TaskSourceEntity child;

    @Column(name = "depth")
    private Integer depth;

    @Column(name = "weighting")
    private Float weighting;

}