package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.TaskSourceVisitor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class TaskSourceToMetricEntityConvertor implements TaskSourceVisitor {

    private final Organization organization;
    private final Schedule schedule;
    private final Map<String, TaskSourceEntity> orgIdNodeIdMap = new HashMap<>();
    private final Function<Long, WorkSchemaNode> idToWorkSchemaNodeFunction;
    private final BiConsumer<WorkSchemaNodeTaskSource, TaskSourceEntity> activeTaskSourceAndEntityConsumer;

    public TaskSourceToMetricEntityConvertor(Organization organization, Function<Long, WorkSchemaNode> idToWorkSchemaNodeFunction, Schedule schedule, BiConsumer<WorkSchemaNodeTaskSource, TaskSourceEntity> activeTaskSourceAndEntityConsumer) {
        this.organization = organization;
        this.idToWorkSchemaNodeFunction = idToWorkSchemaNodeFunction;
        this.schedule = schedule;
        this.activeTaskSourceAndEntityConsumer = activeTaskSourceAndEntityConsumer;
    }

    /**
     * TODO: How do we visit this node and create an entity, without necessarily knowing the containing box, i.e. Organization?
     * Do we allow null for organization?
     * Or do we somehow leave a memo to check later that the organization has been added?
     * */
    @Override
    public void visitCarouselNode(CarouselSchemaNodeFactory carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        visitNode(carouselSchemaNodeFactory);
        childNodes.forEach(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.accept(this));
    }

    private String concatId(WorkSchemaNode workSchemaNode) {
        return String.format("%s:%s", organization.getId(), workSchemaNode.getId());
    }

    @Override
    public void visitSerialNode(SerialSchemaNodeFactory serialSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        visitNode(serialSchemaNodeFactory);
        childNodes.forEach(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.accept(this));
    }

    @Override
    public void visitNode(WorkSchemaNodeTaskSource workSchemaNodeTaskSource) {
        WorkSchemaNode workSchemaNode = idToWorkSchemaNodeFunction.apply(workSchemaNodeTaskSource.getWorkSchemaNode().getId());
        orgIdNodeIdMap.put(concatId(workSchemaNode), new TaskSourceEntity(schedule, organization, workSchemaNode));
    }
}
