package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/** Needs to build on the domain, subdomain hierarchy.
 * Domain needs to replace capacity.
 * */
public interface TessellationBox<U extends Comparable<U>> extends Comparable<TessellationBox<U>>, Subject, SchedulingHierarchy {


    Set<TimetablePeriod> getUnMappedUnitsIncludingParents();

    boolean assignSubDomain(SubDomain<TimetablePeriod> subDomain, CanTessellate<U> occupier);

    long countLocalAvailability(int subDomainSize);

    boolean subDomainIsAvailable(SubDomain<U> uSubDomain);

    int countBoxIntersections();
    Capacity<U> getTotalCapacity();
    Capacity<U> getOccupied();
    Capacity<U> getResidual();
    boolean contains(CanTessellate<U> iCanTessellate);
    boolean excludes(CanTessellate<U> iCanTessellate);
    boolean couldInclude(CanTessellate<U> iCanTessellate);
    boolean add(CanTessellate<U> iCanTessellate);
    boolean remove(CanTessellate<U> iCanTessellate);
    Set<CanTessellate<U>> getContents(); // Returns an unmodifiable view of the items in the box.

    @Nullable
    CanTessellate<U> getOwnerOf(U tessellationUnit);

    /** Returns true if the box has a cache, or false if cache is null.
     * */
    boolean checkResidualCache();

    void clearCache();

    Set<Domain<U>> getDomains();

    Set<Domain<U>> getDomains(SubDomain<U> subDomain);
    Set<Domain<U>> getDomainsWithAvailability();

    Set<U> getUnMappedUnitsThisLevel();

    Set<U> getMappedUnitsIncludingChildren();

    @NotNull
    Set<CanTessellate<U>> getContentsIncludingChildren();

    Set<CanTessellate<U>> getContentsIncludingParents();
}

