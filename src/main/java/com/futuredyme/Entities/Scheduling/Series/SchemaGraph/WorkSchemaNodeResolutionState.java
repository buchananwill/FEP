package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import lombok.Getter;

public class WorkSchemaNodeResolutionState {

    @Getter
    private final WorkSchemaNodeType currentType;

    public WorkSchemaNodeResolutionState(WorkSchemaNodeType currentType) {
        this.currentType = currentType;
    }

    public WorkSchemaNodeResolutionState transition(WorkSchemaNodeType targetType) {
        if (targetType.equals(WorkSchemaNodeType.CAROUSEL_GROUP) || targetType.equals(WorkSchemaNodeType.CAROUSEL_OPTION)) {
            throw new IllegalArgumentException(String.format("%s not supported by this state machine", targetType.name()));
        }
        if (transitionIsPermitted(targetType)) {
            return new WorkSchemaNodeResolutionState(targetType);
        }
        throw new IllegalArgumentException(String.format("Illegal transition: %s to %s", currentType.name(), targetType.name()));
    }

    public boolean transitionIsPermitted(WorkSchemaNodeType targetType) {
        if (targetType.equals(WorkSchemaNodeType.CAROUSEL_GROUP) || targetType.equals(WorkSchemaNodeType.CAROUSEL_OPTION)) {
            return false;
        }
        switch (currentType) {
            case OPEN -> {
                return true;
            }
            case CAROUSEL -> {
                if (targetType.equals(WorkSchemaNodeType.SERIAL) || targetType.equals(WorkSchemaNodeType.LEAF)) {
                    return true;
                }
            }
            case SERIAL -> {
                if (targetType.equals(WorkSchemaNodeType.CAROUSEL) || targetType.equals(WorkSchemaNodeType.LEAF)) {
                    return true;
                }
            }
        }
        return false;
    }


}
