package com.futuredyme.EducationScheduling.Build.Managers;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ModularScheduleBuilderTest {

    private static final String testString1 = "7: All Classes";
    private static final String testString2 = "8: All Classes";


    @Test
    void testStringComparator() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add(testString1);
        strings.add(testString2);
        strings.sort(ModularScheduleBuilder.getStringComparator());
        assertSame(strings.get(0), testString2);
    }
}