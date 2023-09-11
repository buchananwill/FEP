package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Needs to build on the domain, subdomain hierarchy.
 * Domain needs to replace capacity.
 */
public interface TessellationBox<U extends Comparable<U>> extends Comparable<TessellationBox<U>>, Subject, SchedulingHierarchy {

    boolean assignSubDomain(SubDomain<U> subDomain, CanTessellate<U> occupier);

    int countBoxIntersections();

    boolean contains(CanTessellate<U> iCanTessellate);

    boolean excludes(CanTessellate<U> iCanTessellate);

    boolean add(CanTessellate<U> iCanTessellate);

    boolean remove(CanTessellate<U> iCanTessellate);

    @NotNull Set<CanTessellate<U>> getContents(); // Returns an unmodifiable view of the items in the box.

    @NotNull Set<CanTessellate<U>> getContentsIncludingChildren();

    @NotNull Set<CanTessellate<U>> getContentsIncludingParents();

    @Nullable CanTessellate<U> getOwnerOf(U tessellationUnit);

    @NotNull Set<SubDomain<U>> getSubDomains();
    @NotNull Set<SubDomain<U>> getSubDomains(int subDomainSize);

    Set<Domain<U>> getDomains();

    Set<Domain<U>> getDomains(SubDomain<U> subDomain);

    Set<Domain<U>> getDomainsWithAvailability();

    Set<U> getMappedUnitsIncludingParents();

    Set<U> getMappedUnitsIncludingChildren();


    Set<U> getUnMappedUnitsThisLevel();

    Set<U> getUnMappedUnitsIncludingParents();

    Set<U> getUnMappedUnitsFullHierarchy();
}

