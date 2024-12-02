package com.futuredyme.EntityViews.Party;

import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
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
@Table(name = "organization_work_plan", schema = "org_some_data")
public class OrganizationWorkPlan implements SelfSerializing<OrganizationWorkPlan, OrganizationWorkPlanDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Column(name = "work_schema_node_id")
    private Long workSchemaNodeId;

    @Column(name = "type_id")
    private Long typeId;

    @Override
    public OrganizationWorkPlanDto convertToDto() {
        return MapperProvider.getMapper(OrganizationWorkPlanMapper.class).toDto(this);
    }
}