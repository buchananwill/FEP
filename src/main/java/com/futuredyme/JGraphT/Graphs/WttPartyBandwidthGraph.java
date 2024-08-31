package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.Set;

public interface WttPartyBandwidthGraph extends ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> {
}
