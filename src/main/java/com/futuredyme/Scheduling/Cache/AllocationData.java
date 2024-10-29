package com.futuredyme.Scheduling.Cache;

/*
 * AllocationData Class Review:
 *
 * 1. Immutability:
 *    - The class currently allows all its member fields to be changed via setters.
 *      This could make the object mutable, possibly causing thread-safety issues or logical errors.
 *      Consider initializing these values via the constructor to make them final, or at least reduce the number of setters.
 *
 * 2. Consistent Initialization:
 *    - You initialize LessonCycleRegistry and TimetableQuery in the constructor but have setters for
 *      other fields like CourseRegistry and StudentRegistry.
 *      It might be good to align these strategies unless there's a specific reason to differ.
 *
 * 3. Access Control:
 *    - All your methods are public. While this may be necessary, ensure you're not exposing more
 *      than you intend to. Also, it's good practice to minimize the visibility of classes and members
 *      until they actually need to be exposed.
 *
 * 4. Validation:
 *    - There doesn't appear to be any validation when setting the fields. Depending on the integrity
 *      requirements of your application, you may want to validate the inputs before setting them.
 *
 * 5. Null Safety:
 *    - The setters and constructors don't seem to have any null checks. If these fields should not be null,
 *      then these checks could add another layer of security to your data object.
 *
 * 6. Documentation:
 *    - I don't see any comments or Javadoc. As this class serves a nexus role for the whole scheduling
 *      subsystem, some explanatory comments might help future developers understand its role and usage.
 *
 * 7. Method Organization:
 *    - Typically, Java convention is to keep constructors at the top, followed by public methods and then private methods.
 *      However, this is more of a style guide convention, so not a high-priority issue.
 */


import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import lombok.Setter;

import java.util.Map;

public class AllocationData implements AllocationContext {

    @Setter
    private SchedulingWorkProjectSeriesCache masterAllocationStateTracker;
    @Setter
    private TimetableQuery timetableQuery;

    private Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap;

    public AllocationData(SchedulingWorkProjectSeriesCache masterAllocationStateTracker, TimetableQuery timetableQuery, Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap) {
        this.resourceFlowQueryHandlerMap = resourceFlowQueryHandlerMap;
        setMasterAllocationStateTracker(masterAllocationStateTracker);
        setTimetableQuery(timetableQuery);
    }

    @Override
    public TimetableQuery getTimetableQuery() {
        return timetableQuery;
    }

    @Override
    public ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType) {
        return resourceFlowQueryHandlerMap.get(resourceType);
    }

    @Override
    public SchedulingWorkProjectSeriesCache getWorkProjectSeriesCache() {
        return masterAllocationStateTracker;
    }


}
