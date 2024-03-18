package com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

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
    private Set<WorkTaskType> workTaskTypes = new LinkedHashSet<>();

    public Set<WorkTaskType> getServiceProductTypes() {
        return workTaskTypes;
    }

    public void setServiceProductTypes(Set<WorkTaskType> workTaskTypes) {
        this.workTaskTypes = workTaskTypes;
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
}
