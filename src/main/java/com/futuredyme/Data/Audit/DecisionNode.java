package com.futuredyme.Data.Audit;

public interface DecisionNode {

    int countOptions();
    boolean makeDecision();

    void undoDecision();

    boolean makeDifferentDecision();

    void discardOptions();


}
