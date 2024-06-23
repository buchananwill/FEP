package com.futuredyme.Scheduling.Build.TasksWithBoxes;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;

import java.util.List;

public interface TaskSourceBoxCache {

    List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox);

    void registerTaskSourceList(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSources);

    boolean hasList(NoOverlapDomainBox box);

    List<NoOverlapDomainBox> getBoxList();

}
