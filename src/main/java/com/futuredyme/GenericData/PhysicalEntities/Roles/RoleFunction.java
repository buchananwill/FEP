package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.Processes.WorkProcessType;
import jakarta.persistence.*;

@Entity
@Table(name = "role_function", uniqueConstraints = {
        @UniqueConstraint(name = "uc_rolefunction_function_rank", columnNames = {"function_rank", "role_type_id"})
})
public class RoleFunction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "function_rank", nullable = false)
    private Integer functionRank;

    @Column(name = "description")
    private String description;

    @ManyToOne
    @JoinColumn(name = "role_type_id")
    private RoleType roleType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_process_id")
    private WorkProcessType workProcessType;

    public WorkProcessType getWorkProcess() {
        return workProcessType;
    }

    public void setWorkProcess(WorkProcessType workProcessType) {
        this.workProcessType = workProcessType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RoleType getRoleType() {
        return roleType;
    }

    public void setRoleType(RoleType roleType) {
        this.roleType = roleType;
    }

    public Integer getFunctionRank() {
        return functionRank;
    }

    public void setFunctionRank(Integer functionRank) {
        this.functionRank = functionRank;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}