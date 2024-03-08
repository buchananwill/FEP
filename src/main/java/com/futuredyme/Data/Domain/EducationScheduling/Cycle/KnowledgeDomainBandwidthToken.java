package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.Objects;
import java.util.UUID;

@SchedulingLogic.Assumption("Current usage depends on shared tokens being for cycles with exactly the same number of span allocations.")
@Entity
@Table(name = "knowledge_domain_bandwidth_token")
public class KnowledgeDomainBandwidthToken {

    @Id
    private UUID id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private KnowledgeLevel knowledgeLevel;
    private Integer value;
    @OneToMany(mappedBy = "knowledgeDomainBandwidthToken", fetch = FetchType.LAZY, cascade = {CascadeType.ALL})
    private Collection<WorkProjectSeries> workProjectSeries;

    public KnowledgeDomainBandwidthToken(UUID id, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, Integer value) {
        this.id = id;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.value = value;
    }

    public KnowledgeDomainBandwidthToken() {
    }

    protected void setId(UUID id) {
        this.id = id;
    }

    protected void setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
    }

    protected void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    protected void setValue(Integer value) {
        this.value = value;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public Integer getValue() {
        return value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeDomainBandwidthToken that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[";
//                +
//                "courseId=" + getId + ", " +
//                "serviceProductCategory=" + knowledgeDomain + ", " +
//                "serviceProductGroup=" + knowledgeLevel + ", " +
//                "value=" + value + ']';
    }

    public Collection<WorkProjectSeries> getServiceProductCycles() {
        return workProjectSeries;
    }

    public void setServiceProductCycles(Collection<WorkProjectSeries> workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }
}
