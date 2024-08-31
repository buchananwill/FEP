package com.futuredyme.Entities.Roles.Party.UserRole;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Calendar.Calendar;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.PartyRole;
import com.futuredyme.Entities.Roles.Party.Role;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = UserRole.USER_ROLE,
        attributeNodes = {
                @NamedAttributeNode(value = "knowledgeLevelSeries", subgraph = "knowledgeLevelSeries.subgraph"),
                @NamedAttributeNode(value = "party"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeLevelSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                ),

        }
)
@Entity
@Table(name = "user_role")
@Audited
public class UserRole extends Role implements PartyRole<UserRole>, EntityWithType<UserRole, UserRoleType, UserRoleTypeDto>, SelfSerializing<UserRole, UserRoleDto, Long> {

    public static final String USER_ROLE = "userRole";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "knowledge_level_series_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeLevelSeries knowledgeLevelSeries;

    @OneToMany(mappedBy = "toPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    private Party party;

    @ManyToOne
    @JoinColumn(name = "user_role_type_id")
    private UserRoleType userRoleType;
    @OneToMany(mappedBy = "userRole")
    private List<CarouselOrder> carouselOrders = new ArrayList<>();

    public UserRole(KnowledgeLevelSeries knowledgeLevelSeries, Party party) {
        setKnowledgeLevelSeries(knowledgeLevelSeries);
        setParty(party);
        setStartDate(LocalDateTime.now());
        getCalendars().add(new Calendar(this));
    }

    protected UserRole() {
    }

    public UserRoleType getUserRoleType() {
        return userRoleType;
    }

    public void setUserRoleType(UserRoleType userRoleType) {
        this.userRoleType = userRoleType;
    }

    @Override
    public UserRole getRoleType() {
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationships;
    }

    public void setPartyRoleRelationships(Collection<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
    }

    public void setName(String name) {
        super.setName(name);
    }

    @Override
    public Party getParty() {
        return this.party;
    }

    protected void setParty(Party partyAssignedToRole) {
        this.party = partyAssignedToRole;
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeLevelSeries, getParty(), getStartDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserRole that)) return false;
        return Objects.equals(knowledgeLevelSeries, that.getKnowledgeLevelSeries()) && Objects.equals(getParty(), that.getParty()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public KnowledgeLevelSeries getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    protected void setKnowledgeLevelSeries(KnowledgeLevelSeries knowledgeLevelSeries) {
        this.knowledgeLevelSeries = knowledgeLevelSeries;
    }

    @Override
    public UserRoleType getType() {
        return userRoleType;
    }

    @Override
    public void setType(UserRoleType type) {
        this.userRoleType = type;
    }

    @Override
    public UserRoleDto convertToDto() {
        return UserRoleDto.extract(this);
    }

    public List<CarouselOrder> getCarouselOrders() {
        return carouselOrders;
    }


}
