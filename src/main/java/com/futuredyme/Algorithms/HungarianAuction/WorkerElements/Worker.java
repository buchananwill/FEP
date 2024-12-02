package com.futuredyme.Algorithms.HungarianAuction.WorkerElements;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;

public interface Worker<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {

    int getIndex();

}
