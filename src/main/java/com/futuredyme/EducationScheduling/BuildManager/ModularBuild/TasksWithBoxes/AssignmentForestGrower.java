package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TasksWithBoxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.PartyBoxCache;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Tasks.AssignmentResolverConcrete;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;

import java.util.*;

public class AssignmentForestGrower {

    private final PartyBoxCache partyBoxCache;
    private final TaskSourceBoxCache taskSourceBoxCache;
    private final AssignmentResolverConcrete assignmentResolverConcrete;

    public AssignmentForestGrower(PartyBoxCache partyBoxCache, AssignmentResolverConcrete assignmentResolverConcrete) {
        this.partyBoxCache = partyBoxCache;
        this.assignmentResolverConcrete = assignmentResolverConcrete;
        taskSourceBoxCache = new MapTaskSourceBoxCache();
    }

    private static void validateRoot(WorkSchemaNodeAssignment rootAssignmentTree) {
        if (!rootAssignmentTree.getOrganization().getClosureManager().isUniqueRoot()) throw new IllegalArgumentException("Must build forest beginning at a unique root.");
    }

    public TaskSourceBoxCache getTaskSourceBoxCache() {
        return taskSourceBoxCache;
    }

    public void growForest(WorkSchemaNodeAssignment rootAssignmentTree) {
        validateRoot(rootAssignmentTree);
        Map<Organization, List<Organization>> organizationListMap = parseForestStructure(rootAssignmentTree.getOrganization());
        growAssignmentTrees(organizationListMap);
    }

    private void growAssignmentTrees(Map<Organization, List<Organization>> organizationListMap) {
        for (Map.Entry<Organization, List<Organization>> organizationListEntry : organizationListMap.entrySet()) {
            Organization parent = organizationListEntry.getKey();
            List<Organization> children = organizationListEntry.getValue();
            growTree(parent);
            children.forEach(this::growTree);
        }
    }

    private void growTree(Organization parent) {
        WorkSchemaNodeAssignment workSchemaNodeAssignment = parent.getWorkSchemaNodeAssignment();
        if (workSchemaNodeAssignment == null) return;
        NoOverlapDomainBox box = partyBoxCache.getBox(parent);
        if (taskSourceBoxCache.hasList(box)) return;
        List<WorkSchemaNodeTaskSource> schemaNodeTaskSources = assignmentResolverConcrete.apply(workSchemaNodeAssignment);
        schemaNodeTaskSources.forEach(source -> source.setBoxToConstrainCycle(box));
        taskSourceBoxCache.registerTaskSourceList(box, schemaNodeTaskSources);
    }

    private Map<Organization, List<Organization>> parseForestStructure(Organization localRoot) {
        Map<Organization, List<Organization>> responseMap = new HashMap<>();
        NoOverlapDomainBox box = partyBoxCache.getBox(localRoot);
        Set<Organization> children = localRoot.getClosureManager().getChildren(1);
        if (children.isEmpty()) {
            responseMap.put(localRoot, new ArrayList<>());
            return responseMap;
        }
        responseMap.put(localRoot, new ArrayList<>(children));
        for (Organization child : children) {
            NoOverlapDomainBox childBox = partyBoxCache.getBox(child);
            box.registerChild(childBox);
            Map<Organization, List<Organization>> mapOfChildrenOfChild = parseForestStructure(child);
            responseMap.putAll(mapOfChildrenOfChild);
        }
        return responseMap;
    }
}
