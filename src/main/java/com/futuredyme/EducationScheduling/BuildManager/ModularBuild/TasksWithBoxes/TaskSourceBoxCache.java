package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TasksWithBoxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;

import java.util.List;

public interface TaskSourceBoxCache {

    List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox);

    void registerTaskSourceList(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSources);

    boolean hasList(NoOverlapDomainBox box);

    List<NoOverlapDomainBox> getBoxList();

}
