package com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes;

import com.futuredyme.Dto.WorkTypeCategoryDto;
import com.futuredyme.Dto.mapping.WorkTypeCategoryMapper;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.Validation.WorkValidationType;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Setter
@Getter
@Entity
@Table(name = "work_type_category")
@Audited
public class WorkTypeCategory implements SelfSerializing<WorkTypeCategory, WorkTypeCategoryDto, Long>, Nameable {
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

    public WorkTypeCategory() {
    }

    public WorkTypeCategory(String name) {
        this.name = name;
    }

    @Override
    public WorkTypeCategoryDto convertToDto() {
        return MapperProvider.getMapper(WorkTypeCategoryMapper.class).toDto(this);
    }
}