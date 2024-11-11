package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.WorkSchemaNodeLeafDto;
import com.futuredyme.Dto.mapping.WorkSchemaNodeLeafMapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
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
@Table(name = "work_schema_node_leaves_and_root_roll_ups")
public class WorkSchemaNodeLeaf implements SelfSerializing<WorkSchemaNodeLeaf, WorkSchemaNodeLeafDto, Long> {
    @Id
    @Column(name = "work_schema_node_id")
    private Long id;

    @Column(name = "work_project_series_schema_id")
    private Long workProjectSeriesSchemaId;

    @Column(name = "number_needed")
    private Double numberNeeded;

    @JoinColumn(name = "root_id")
    @ManyToOne
    private WorkSchemaNodeRootTotalDeliveryAllocationRollup root;

    @Override
    public WorkSchemaNodeLeafDto convertToDto() {
        return MapperProvider.getMapper(WorkSchemaNodeLeafMapper.class).toDto(this);
    }


}