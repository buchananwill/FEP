package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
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
@Table(name = "auto_carousel_group_options", schema = "org_example")
public class AutoCarouselGroupOption {

    @EmbeddedId
    private AutoCarouselGroupOptionId id;


}