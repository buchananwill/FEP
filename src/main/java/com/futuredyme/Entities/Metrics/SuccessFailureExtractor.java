package com.futuredyme.Entities.Metrics;

public interface SuccessFailureExtractor {

    int getSuccessCount(int nodeNumber);
    int getFailureCount(int nodeNumber);
}
