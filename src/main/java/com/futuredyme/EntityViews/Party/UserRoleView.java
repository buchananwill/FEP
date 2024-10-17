package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "user_role_view")
public class UserRoleView {
    @Id
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "thru_date")
    private LocalDateTime thruDate;

    @Column(name = "party_id")
    private Long partyId;

    @Size(max = 255)
    @Column(name = "knowledge_level_series_name")
    private String knowledgeLevelSeriesName;

    @Column(name = "knowledge_level_series_id")
    private Long knowledgeLevelSeriesId;

    @Column(name = "party_name", length = Integer.MAX_VALUE)
    private String partyName;

    @Column(name = "party_type", length = Integer.MAX_VALUE)
    private String partyType;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 255)
    @Column(name = "user_role_type_name")
    private String userRoleTypeName;

    @Column(name = "user_role_type_id")
    private Long userRoleTypeId;

}