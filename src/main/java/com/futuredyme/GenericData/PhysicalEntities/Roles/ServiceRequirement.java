package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Objects;
@NamedEntityGraph(
        name = "serviceRequirement.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "userRole", subgraph = "userPartyRole.subgraph")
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
@Audited
public class ServiceRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "knowledge_level_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeLevel knowledgeLevel;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    public ServiceRequirement(KnowledgeLevel knowledgeLevel, KnowledgeDomain knowledgeDomain, UserRole userRole) {
        this.knowledgeLevel = knowledgeLevel;
        this.knowledgeDomain = knowledgeDomain;
        this.userRole = userRole;
    }

    protected ServiceRequirement() {
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(knowledgeLevel, knowledgeDomain, userRole);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRequirement that)) return false;
        return Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(userRole, that.getUserPartyRole());
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public UserRole getUserPartyRole() {
        return userRole;
    }

    protected ServiceRequirement setUserPartyRole(UserRole userRole) {
        this.userRole = userRole;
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