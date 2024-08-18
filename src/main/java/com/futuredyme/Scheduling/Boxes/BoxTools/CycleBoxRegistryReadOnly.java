package com.futuredyme.Scheduling.Boxes.BoxTools;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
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
