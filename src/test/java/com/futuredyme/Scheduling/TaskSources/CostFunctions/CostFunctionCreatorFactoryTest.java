package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CostFunctionCreatorFactoryTest {


    public static final int CURRENT_NUMBER_OF_COST_FUNCTIONS = 5; // PARTY_CYCLE_SUBSPAN_CONCURRENCY INACTIVE CURRENTLY

    @BeforeEach
    void setUp() {
    }

    @Test
    void getDefaultList() {
        assertEquals(CURRENT_NUMBER_OF_COST_FUNCTIONS, CostFunctionCreatorFactory.getDefaultList().size());
    }

    @Test
    void create() {
        List<CostFunctionCreator> costFunctionCreators = new CostFunctionCreatorFactory().create(CostFunctionCreatorFactory.getDefaultList());
        assertEquals(CURRENT_NUMBER_OF_COST_FUNCTIONS, costFunctionCreators.size());

    }
}