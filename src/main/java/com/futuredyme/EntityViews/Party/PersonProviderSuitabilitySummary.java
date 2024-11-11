package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "person_provider_suitability_summary", schema = "org_example")
public class PersonProviderSuitabilitySummary {
    @EmbeddedId
    private PersonProviderSuitabilitySummaryId id;

    @Column(name = "rating")
    private Float rating;

}