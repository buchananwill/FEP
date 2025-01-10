package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;

/**
 * Projection for {@link WorkSchema}
 */
public interface WorkSchemaUserToProviderRatio {
    float getUserToProviderRatio();
}