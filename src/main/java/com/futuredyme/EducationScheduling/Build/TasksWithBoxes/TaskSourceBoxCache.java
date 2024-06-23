package com.futuredyme.EducationScheduling.Build.TasksWithBoxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;

public interface TaskSourceBoxCache {

    List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox);

    void registerTaskSourceList(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSources);

    boolean hasList(NoOverlapDomainBox box);

    List<NoOverlapDomainBox> getBoxList();

}
