package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * DTO for {@link KnowledgeDomainsWithParentAndRgb}
 */
public record KnowledgeDomainsWithParentAndRgbDto(@Size(max = 255) String name, @Size(max = 3) String shortCode,
                                                  @Size(max = 255) String parentKnowledgeDomain,
                                                  @Length(max = 18) String cssRgb) implements Serializable {
}