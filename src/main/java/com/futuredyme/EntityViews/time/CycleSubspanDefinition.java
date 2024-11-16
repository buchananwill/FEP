package com.futuredyme.EntityViews.time;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "cycle_subspan_definitions", schema = "org_example")
public class CycleSubspanDefinition {
    @EmbeddedId
    private CycleSubspanDefinitionId id;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "begins_groups_of_size", length = Integer.MAX_VALUE)
    private String beginsGroupsOfSize;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

}