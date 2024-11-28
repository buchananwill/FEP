package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import lombok.Getter;

import java.util.Set;

import static com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeType.*;

public class WorkSchemaNodeResolutionState {

    @Getter
    private final WorkSchemaNodeType nodeType;

    public WorkSchemaNodeResolutionState(WorkSchemaNodeType nodeType) {
        this.nodeType = nodeType;
    }

    public WorkSchemaNodeResolutionState determineNextState(WorkSchemaNodeType targetType) {
        if (transitionIsPermitted(targetType)) {
            switch (targetType) {
                case SERIAL, CAROUSEL, LEAF -> {
                    return new WorkSchemaNodeResolutionState(targetType);
                }
                case CAROUSEL_GROUP -> {
                    if (nodeType.equals(OPEN)) {
                        return new WorkSchemaNodeResolutionState(OPEN);
                    } else {
                        return new WorkSchemaNodeResolutionState(SERIAL);
                    }
                }
                case CAROUSEL_OPTION -> {
                    return new WorkSchemaNodeResolutionState(LEAF);
                }
                case OPEN -> {
                    if (nodeType.equals(OPEN)) {
                        return new WorkSchemaNodeResolutionState(targetType);
                    } else {
                        return new WorkSchemaNodeResolutionState(SERIAL);
                    }

                }
            }
        }
        throw new IllegalArgumentException(String.format("Illegal transition: %s to %s", nodeType.name(), targetType.name()));
    }

    public boolean transitionIsPermitted(WorkSchemaNodeType targetType) {
        switch (nodeType) {
            case OPEN -> {
                return !targetType.equals(WorkSchemaNodeType.CAROUSEL_OPTION);
            }
            case CAROUSEL -> {
                if (Set.of(SERIAL, LEAF, CAROUSEL_OPTION, CAROUSEL_GROUP).contains(targetType)) {
                    return true;
                }
            }
            case SERIAL -> {
                if (Set.of(CAROUSEL, LEAF).contains(targetType)) {
                    return true;
                }
            }
        }
        return false;
    }


}
