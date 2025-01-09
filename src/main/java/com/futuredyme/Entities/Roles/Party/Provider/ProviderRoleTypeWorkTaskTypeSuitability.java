package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import jakarta.persistence.*;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import static com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService._16_BIT_RANGE;
import static com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService._32_BIT_RANGE;

/**
 * Describes the suitability of a given party to perform a given role type within a given task type.
 * */
@Entity
@Table(name = "provider_role_type_work_task_type_suitability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_provider_role_type_work_task_type_suitability", columnNames = {"party_id", "provider_role_type_id", "work_task_type_id"})
})
@Audited
public class ProviderRoleTypeWorkTaskTypeSuitability implements
        SelfSerializing<ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, Long> ,
        TriIntersectionEntityRead<Party, WorkType, ProviderRoleType>,
        RatingEntity,
        SuitabilityEntity<Party, WorkType, ProviderRoleType>,
        IdSettable<Long>
{
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_role_type_id", nullable = false)
    private ProviderRoleType providerRoleType;
    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private WorkType workType;

    @Setter
    @Column(name = "rating", nullable = false)
    private Float rating = 0F;


    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public Party getParty() {
        return party;
    }

    /**
     * For HIBERNATE
     * */
    protected ProviderRoleTypeWorkTaskTypeSuitability() {
    }

    public ProviderRoleTypeWorkTaskTypeSuitability(@NotNull Party party,@NotNull ProviderRoleType providerRoleType,@NotNull WorkType workType) {
        this.party = party;
        this.providerRoleType = providerRoleType;
        this.workType = workType;
        this.id = party.getId() * _32_BIT_RANGE + providerRoleType.getId() * _16_BIT_RANGE + workType.getId();
        party.getWorkTaskTypeProviderRoleTypeSuitabilities().add(this);
        providerRoleType.getWorkTaskTypeProviderRoleTypeSuitabilities().add(this);
        workType.getProviderRoleTypeWorkTaskTypeSuitabilities().add(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderRoleTypeWorkTaskTypeSuitability that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        else return Objects.equals(party, that.getParty()) && Objects.equals(workType, that.getWorkType()) && Objects.equals(providerRoleType, that.getProviderRoleType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(party, workType, providerRoleType);
    }



    public WorkType getWorkType() {
        return workType;
    }

    public ProviderRoleTypeWorkTaskTypeSuitability setWorkType(WorkType workType) {
        this.workType = workType;
        return this;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Float getRating() {
        return rating;
    }

    @Override
    public ProviderRoleTypeWorkTaskTypeSuitabilityDto convertToDto() {
        return new ProviderRoleTypeWorkTaskTypeSuitabilityDto(this);
    }

    @Override
    public Party getEntityA() {
        return getParty();
    }

    @Override
    public WorkType getEntityB() {
        return getWorkType();
    }

    @Override
    public ProviderRoleType getEntityC() {
        return getProviderRoleType();
    }
}