package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.Objects;
@NamedEntityGraph(
        name = "serviceRequirement.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "userPartyRole", subgraph = "userPartyRole.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "levelOrdinal")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                ),
                @NamedSubgraph(
                        name = "userPartyRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Entity
@Table(name = AcademicConstants.SERVICEREQUIREMENT_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_servicerequirement", columnNames = {"knowledge_level_id", "knowledge_domain_id", "user_party_role_id"})
})
public class ServiceRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICEREQUIREMENT_COLUMN_ID_NAME, nullable = false)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_level_id", nullable = false)
    private KnowledgeLevel knowledgeLevel;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole userPartyRole;

    public ServiceRequirement(KnowledgeLevel knowledgeLevel, KnowledgeDomain knowledgeDomain, UserPartyRole userPartyRole) {
        this.knowledgeLevel = knowledgeLevel;
        this.knowledgeDomain = knowledgeDomain;
        this.userPartyRole = userPartyRole;
    }

    protected ServiceRequirement() {
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeLevel, knowledgeDomain, userPartyRole);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRequirement that)) return false;
        return Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(userPartyRole, that.getUserPartyRole());
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    protected ServiceRequirement setUserPartyRole(UserPartyRole userPartyRole) {
        this.userPartyRole = userPartyRole;
        return this;
    }

    protected ServiceRequirement setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
        return this;
    }

    protected void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }
}