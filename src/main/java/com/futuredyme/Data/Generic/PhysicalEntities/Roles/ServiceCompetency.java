package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

@Entity
@Table(name = AcademicConstants.SERVICECOMPETENCY_TABLE_NAME)
public class ServiceCompetency {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_ID_NAME, nullable = false)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_party_role_id", nullable = false)
    private ProviderPartyRole providerPartyRole;
    @Column(name = AcademicConstants.SERVICECOMPETENCY_COLUMN_COMPETENCYRATING_NAME, nullable = false)
    private Float competencyRating = 1F;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_level_id", nullable = false)
    private KnowledgeLevel knowledgeLevel;

    protected ServiceCompetency() {
    }

    public ServiceCompetency(ProviderPartyRole providerPartyRole, KnowledgeLevel knowledgeLevel) {
        this.providerPartyRole = providerPartyRole;
        this.knowledgeLevel = knowledgeLevel;
    }

    public Long getId() {
        return id;
    }

    public ServiceCompetency setId(Long id) {
        this.id = id;
        return this;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public ServiceCompetency setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
        return this;
    }

    public Float getCompetencyRating() {
        return competencyRating;
    }

    public ServiceCompetency setCompetencyRating(Float competencyRating) {
        this.competencyRating = competencyRating;
        return this;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    public ServiceCompetency setProviderPartyRole(ProviderPartyRole providerPartyRole) {
        this.providerPartyRole = providerPartyRole;
        return this;
    }

}