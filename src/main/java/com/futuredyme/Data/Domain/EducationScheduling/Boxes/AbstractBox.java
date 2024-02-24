package com.futuredyme.Data.Domain.EducationScheduling.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;

import java.util.concurrent.atomic.AtomicInteger;

public abstract class AbstractBox<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements TessellationBox<T,W> {
    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected String description;

    public AbstractBox() {
        id = containerCount.incrementAndGet();
    }

    @Override
    public int getId() {
        return this.id;
    }

    public String getDescription() {
        return description;
    }

    public abstract AbstractBox<T,W> setDescription(String description);
}
