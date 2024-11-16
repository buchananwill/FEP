package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation;

import com.futuredyme.Dto.ValidationTypeDto;
import com.futuredyme.Dto.mapping.ValidationTypeMapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Entity
@Table(name = "work_validation_type")
@Inheritance(strategy = InheritanceType.JOINED)
public class WorkValidationType implements LongIdentifiable {

    @Setter
    @Basic
    String name;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "workValidationType", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    public WorkValidationType(String name) {
        this.name = name;
    }

    public WorkValidationType() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkValidationType that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public ValidationTypeDto convertToDto() {
        return MapperProvider.getMapper(ValidationTypeMapper.class).toDto(this);
    };
}
