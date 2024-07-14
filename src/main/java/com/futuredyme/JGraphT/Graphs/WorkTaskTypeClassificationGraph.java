package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;

/**
 * This graph has no explicit requirement for it to only contain a single ProviderRoleType,
 * HOWEVER it implicitly only allows a WorkTaskType to be given a single classification.
 * This means that a WorkTaskType with multiple ProviderRoleType requirements would NOT be able to fully represent its identity.
 * IDEA: We flip the requirement so that it is OneToMany Requirement:WTT, and add "RequirementItem".
 * Now, Many WorkTaskTypes will share the same Requirement, and the requirementItem references a providerRoleType.
 * The Classification now references a single Requirement, which then contains zero or more ProviderRoleTypes.
 * 1. Replace the code checking singleton equality with Set.contains() for assessing requirement connectivity.
 * 2. Classification holds a set of RoleType references.
 * 3. Requirement is remodelled to persist this data.
 * */
public class WorkTaskTypeClassificationGraph extends GenericClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> {


}
