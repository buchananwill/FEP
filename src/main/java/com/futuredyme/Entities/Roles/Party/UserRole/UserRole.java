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
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;
import java.util.*;


@NamedEntityGraph(
        name = UserRole.USER_PARTY_ROLE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph"),
                @NamedAttributeNode(value = "party"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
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

    public static final String USER_PARTY_ROLE_GRAPH = "userPartyRole";
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_category_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "toPartyRole")

    private Collection<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Party party;

    @ManyToOne
    @JoinColumn(name = "user_role_type_id")
    private UserRoleType userRoleType;
    @OneToOne(mappedBy = "userRole")
    private CarouselOrder carouselOrder;

    public UserRole(ServiceCategory serviceCategory, Party party) {
        setServiceCategory(serviceCategory);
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

    protected UserRole setParty(Party partyAssignedToRole) {
        this.party = partyAssignedToRole;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceCategory, getParty(), getStartDate());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserRole that)) return false;
        return Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(getParty(), that.getParty()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    protected UserRole setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
        return this;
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

    public CarouselOrder getCarouselOrder() {
        return carouselOrder;
    }

    public void setCarouselOrder(CarouselOrder carouselOrder) {
        this.carouselOrder = carouselOrder;
    }
}
