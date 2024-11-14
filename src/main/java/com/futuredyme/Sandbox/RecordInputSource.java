package com.futuredyme.Sandbox;

import com.futuredyme.Sandbox.SchoolGenerators.UpwardsRecursingHierarchyInputSource;

import java.util.Map;
import java.util.Set;

public record RecordInputSource<Dto>(Set<Dto> dtoSet, Map<Dto, Set<Dto>> childToParentsMap) implements UpwardsRecursingHierarchyInputSource<Dto> {
    @Override
    public Set<Dto> getDtoSet() {
        return dtoSet;
    }

    @Override
    public Map<Dto, Set<Dto>> getChildToParentsMap() {
        return childToParentsMap;
    }
}
