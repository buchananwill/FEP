package com.futuredyme.Algorithms.Tessellation;

public interface ResourceMonitor {

    void addObserver(Observer o);

    void removeObserver(Observer o);

    void notifyFullStack();
}
