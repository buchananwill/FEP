package com.futuredyme.EducationScheduling.Build.TasksWithBoxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapTaskSourceBoxCache implements TaskSourceBoxCache {

    private final Map<NoOverlapDomainBox, List<WorkSchemaNodeTaskSource>> boxToTaskSourceListMap = new HashMap<>();


    @Override
    public void registerTaskSourceList(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSources) {
        boxToTaskSourceListMap.put(box, taskSources);
    }

    @Override
    public boolean hasList(NoOverlapDomainBox box) {
        return boxToTaskSourceListMap.containsKey(box);
    }

    @Override
    public List<NoOverlapDomainBox> getBoxList() {
        return boxToTaskSourceListMap.keySet().stream().toList();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> getTaskSourceList(NoOverlapDomainBox noOverlapDomainBox) {
        return boxToTaskSourceListMap.get(noOverlapDomainBox);
    }
}
