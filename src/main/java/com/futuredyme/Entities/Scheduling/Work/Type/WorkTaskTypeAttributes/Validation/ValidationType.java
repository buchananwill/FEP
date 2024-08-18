package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation;

import com.futuredyme.Dto.ValidationTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "delivery_validation_type")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class ValidationType implements LongIdentifiable {

    @Basic
    String name;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "validationType", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    public List<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidationType that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public abstract ValidationTypeDto convertToDto();
}
