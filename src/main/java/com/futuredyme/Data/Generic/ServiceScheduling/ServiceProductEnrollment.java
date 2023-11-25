package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "service_product_enrollment", uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductenrollment", columnNames = {"schedule_version_id", "cycle_subspan_id", "party_id"})
})
public class ServiceProductEnrollment {
    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "schedule_version_id", nullable = false)
    private Schedule schedule;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "service_product_cycle_enrollment_id", nullable = false)
    private ServiceProductCycleEnrollment serviceProductCycleEnrollment;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole userPartyRole;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public ServiceProductCycleEnrollment getServiceProductCycleEnrollment() {
        return serviceProductCycleEnrollment;
    }

    public void setServiceProductCycleEnrollment(ServiceProductCycleEnrollment serviceProductCycleEnrollment) {
        this.serviceProductCycleEnrollment = serviceProductCycleEnrollment;
        this.setScheduleVersion(serviceProductCycleEnrollment.getServiceProductCycle().getScheduleVersion());
    }

    public Party getParty() {
        return party;
    }

    private void setParty(Party party) {
        this.party = party;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductEnrollment that)) return false;
        return Objects.equals(schedule, that.getScheduleVersion()) && Objects.equals(serviceProductCycleEnrollment, that.getServiceProductCycleEnrollment()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(userPartyRole, that.getUserPartyRole());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, serviceProductCycleEnrollment, cycleSubspan, userPartyRole);
    }

    public ServiceProductEnrollment() {
    }

    public ServiceProductEnrollment(ServiceProductCycleEnrollment serviceProductCycleEnrollment, UserPartyRole userPartyRole, CycleSubspan cycleSubspan) {
        setServiceProductCycleEnrollment(serviceProductCycleEnrollment);
        setUserPartyRole(userPartyRole);
        setCycleSubspan(cycleSubspan);
    }

    public Schedule getScheduleVersion() {
        return schedule;
    }

    public void setScheduleVersion(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getServiceProductEnrollments().remove(this);
        }
        this.schedule = schedule;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setCycleSubspan(CycleSubspan cycleSubspan) {
        this.cycleSubspan = cycleSubspan;
    }

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    protected void setUserPartyRole(UserPartyRole userPartyRole) {
        this.userPartyRole = userPartyRole;
        setParty(userPartyRole.getPartyAssignedToRole());
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

}