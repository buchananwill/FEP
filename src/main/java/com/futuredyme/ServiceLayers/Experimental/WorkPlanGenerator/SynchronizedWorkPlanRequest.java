package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import java.util.List;

/**
 * Represents a request to create a parallel work plan.
 *
 * @param name The name of the parallel work plan, serving as a unique identifier or descriptor.
 * @param workSchemaList A list of IDs from which the child nodes will be generated.
 * @param groupSize Specifies the group size for synchronized processing:
 *                  - A value of 1 results in a single separate {@link com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel}
 *                    for each work schema.
 *                  - A value greater than 1 results in a {@link com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup}
 *                    containing the indicated number of Carousels. In this case, work schemas are added as
 *                    {@link com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption}, not directly assigned nodes.
 * @param organizationRepeatCount Indicates whether the associated organizations will attend as a single block or
 *                    as duplicate independent parallel blocks.
 * @param userCount For single Carousels, the user count is required along with the repeat count
 *                  to determine the number of child nodes each Carousel needs.
 */
public record SynchronizedWorkPlanRequest(
        String name,
        List<Long> workSchemaList,
        int userCount,
        int organizationRepeatCount,
        int groupSize
) {
}
