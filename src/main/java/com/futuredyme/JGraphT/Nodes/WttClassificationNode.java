package com.futuredyme.JGraphT.Nodes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;

import java.util.Set;

public interface WttClassificationNode<T extends LongIdentifiable> extends ClassificationNode<WorkTaskType,T, Set<WorkTaskTypeResourceRequirement>> {
}
