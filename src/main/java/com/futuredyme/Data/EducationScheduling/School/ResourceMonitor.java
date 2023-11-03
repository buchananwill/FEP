package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Tessellation.Observer;

public interface ResourceMonitor {

    void addObserver(Observer o);

    void removeObserver(Observer o);

    void notifyFullStack();
}
