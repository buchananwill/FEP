package com.futuredyme.Algorithms.QueueTree;

public interface QueueProcessInterceptor extends QueueProcessObserver{

    boolean allowProcessForwards();

    void setAllowProcessForwards(boolean state);

}
