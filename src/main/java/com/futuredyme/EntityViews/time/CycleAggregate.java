package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Time.Cycle;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Immutable
@Table(name = "cycle_aggregate_view")
public class CycleAggregate {

    @Id
    @Column(name = "id")
    private Long id;

    @OneToOne
    @MapsId
    private Cycle cycle;

    @Column(name = "cycle_subspan_count")
    private Integer cycleSubspanCount;

    @Column(name = "cycle_subspan_group_count")
    private Integer cycleSubspanGroupCount;

    @Column(name = "max_cycle_subspan_group_size")
    private Integer maxCycleSubspanGroupSize;

    @Column(name = "min_cycle_subspan_group_size")
    private Integer minCycleSubspanGroupSize;

    // Map as String for both PostgreSQL and MySQL
    @Column(name = "cycle_subspan_group_sizes")
    private String cycleSubspanGroupSizes;

    // Getters and Setters

    // This method parses the string into a List<Integer>
    public List<Integer> getCycleSubspanGroupSizes() {
        if (cycleSubspanGroupSizes == null || cycleSubspanGroupSizes.isEmpty()) {
            return Collections.emptyList();
        }
        // Split the comma-separated string and convert it to a list of integers
        return Arrays.stream(cycleSubspanGroupSizes.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}
