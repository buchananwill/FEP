package com.futuredyme.Scheduling.Build.Process;

import com.futuredyme.Algorithms.QueueTree.QueueProcessInterceptor;

public class LatchingQueueProcessInterceptor implements QueueProcessInterceptor {

    private boolean allowProcessForwards = true;

    @Override
    public boolean allowProcessForwards() {
        return allowProcessForwards;
    }

    @Override
    public void setAllowProcessForwards(boolean state) {
        allowProcessForwards &= state;
    }

    @Override
    public void signalQueueStepBegin() {
        allowProcessForwards = true;
    }
}
