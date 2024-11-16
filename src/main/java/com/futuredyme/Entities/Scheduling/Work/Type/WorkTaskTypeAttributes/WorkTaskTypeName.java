package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.mapping.WorkTaskTypeNameMapper;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Setter
@Getter
@Entity
@Table(name = "work_task_type_name")
@Audited
public class WorkTaskTypeName implements SelfSerializing<WorkTaskTypeName, WorkTaskTypeNameDto, Long>, Nameable {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private Long id;

    @Column(name = "name")
    @NotBlank
    @NotEmpty
    private String name;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_validation_type_id")
    private WorkValidationType workValidationType;

    public WorkTaskTypeName() {
    }

    public WorkTaskTypeName(String name) {
        this.name = name;
    }

    @Override
    public WorkTaskTypeNameDto convertToDto() {
        return MapperProvider.getMapper(WorkTaskTypeNameMapper.class).toDto(this);
    }
}