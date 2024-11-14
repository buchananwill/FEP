package com.futuredyme.Sandbox.SchoolGenerators;

import java.util.Map;
import java.util.Set;

/**
 * 1. Supply the list of Node names.
 * 2. Supply the Map of [child name] String to [parent names] List of Strings
 * */
public interface UpwardsRecursingHierarchyInputSource<Dto> {

    Set<Dto> getDtoSet();
    Map<Dto, Set<Dto>> getChildToParentsMap();

}
