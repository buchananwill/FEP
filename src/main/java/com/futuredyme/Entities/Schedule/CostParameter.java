package com.futuredyme.Entities.Schedule;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "cost_parameter", uniqueConstraints = {
        @UniqueConstraint(name = "uc_cost_parameter_name", columnNames = {"name", "schedule_id"}),
        @UniqueConstraint(name = "uc_costparameter_schedule_id", columnNames = {"schedule_id", "position"})
})
@Audited
public class CostParameter {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name")
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(name = "position", nullable = false)
    private Integer position;

    public CostParameter(Schedule schedule, String stringKey, int position) {
        this.schedule=schedule;
        this.name=stringKey;
        this.position=position;
    }

    /**
     * Hibernate
     * */
    protected CostParameter() {
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}