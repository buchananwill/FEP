package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public interface CycleBoxRegistryReadOnly {


    boolean containsAll(@NotNull Collection<NoOverlapDomainBox> tessellationBoxCollection);

    List<NoOverlapDomainBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel);

    @Nullable NoOverlapDomainBox getYearGroupBox(KnowledgeLevel serviceProductGroup);

    List<NoOverlapDomainBox> getIntersectingBoxes(KnowledgeLevel knowledgeLevel);
}
