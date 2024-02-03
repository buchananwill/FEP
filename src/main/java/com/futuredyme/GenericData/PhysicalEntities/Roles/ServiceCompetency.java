package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Entity
@Table(name = AcademicConstants.SERVICECOMPETENCY_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_servicecompetency", columnNames = {"provider_role_id", "service_product_type_id"})
})
@Audited
public class ServiceCompetency {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_ID_NAME, nullable = false)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "provider_role_id", nullable = false)
    private ProviderRole providerRole;
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_COMPETENCYRATING_NAME, nullable = false)
    private Float competencyRating = 1F;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "service_product_type_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceProductType serviceProductType;

    protected ServiceCompetency() {
    }

    public ServiceCompetency(ProviderRole providerRole) {
        this.providerRole = providerRole;
    }

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public ServiceCompetency setServiceProductType(ServiceProductType serviceProductType) {
        this.serviceProductType = serviceProductType;
        return this;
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

    public ProviderRole getProviderRole() {
        return providerRole;
    }

    public ServiceCompetency setProviderPartyRole(ProviderRole providerRole) {
        this.providerRole = providerRole;
        return this;
    }

}