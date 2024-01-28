package com.futuredyme.Generic.PhysicalEntities.Roles;

import com.futuredyme.Generic.Data.Roles.Role;
import com.futuredyme.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

@Entity
@Table(name = AcademicConstants.SERVICECOMPETENCY_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_servicecompetency", columnNames = {"provider_role_id", "service_product_type_id"})
})
public class ServiceCompetency {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_ID_NAME, nullable = false)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "provider_role_id", nullable = false)
    private Role role;
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_COMPETENCYRATING_NAME, nullable = false)
    private Float competencyRating = 1F;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "service_product_type_id", nullable = false)
    private ServiceProductType serviceProductType;

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public ServiceCompetency setServiceProductType(ServiceProductType serviceProductType) {
        this.serviceProductType = serviceProductType;
        return this;
    }

    protected ServiceCompetency() {
    }

    public ServiceCompetency(Role role) {
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public ServiceCompetency setId(Long id) {
        this.id = id;
        return this;
    }

    public Float getCompetencyRating() {
        return competencyRating;
    }

    public ServiceCompetency setCompetencyRating(Float competencyRating) {
        this.competencyRating = competencyRating;
        return this;
    }

    public Role getRole() {
        return role;
    }

    public ServiceCompetency setProviderPartyRole(Role providerRole) {
        this.role = providerRole;
        return this;
    }

}