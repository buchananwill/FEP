package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@SchedulingLogic.Assumption("Current usage depends on shared tokens being for cycles with exactly the same number of span allocations.")
@Entity
public final class KnowledgeDomainBandwidthToken {

    @Id
    private UUID id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private KnowledgeLevel knowledgeLevel;
    private Integer value;

    public KnowledgeDomainBandwidthToken(UUID id, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, Integer value) {
        this.id = id;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.value = value;
    }

    public KnowledgeDomainBandwidthToken() {
    }

    public UUID getId() {
        return id;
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
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (KnowledgeDomainBandwidthToken) obj;
        return Objects.equals(this.getId(), that.getId()) &&
                Objects.equals(this.getKnowledgeDomain(), that.getKnowledgeDomain()) &&
                Objects.equals(this.getKnowledgeLevel(), that.getKnowledgeLevel()) &&
                Objects.equals(this.getValue(), that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, knowledgeDomain, knowledgeLevel, value);
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[" +
                "courseId=" + id + ", " +
                "serviceProductCategory=" + knowledgeDomain + ", " +
                "serviceProductGroup=" + knowledgeLevel + ", " +
                "value=" + value + ']';
    }

}
