package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;

import java.util.Set;

public interface WorkTaskTypeBandwidthGraph<T extends LongIdentifiable, E> extends ClassificationGraph<WorkTaskType,T, Set<WorkTaskTypeResourceRequirement>, E> {
}
