package com.futuredyme.Sandbox.CoreTypes;

import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;

import java.util.Map;

public class JuddPartyConstants {
    public static void compileTeachersPerSubjectMap(Map<String, Integer> teachersPerSubjectMap) {
        teachersPerSubjectMap.put(AcademicConstants.ART, 3);
        teachersPerSubjectMap.put(AcademicConstants.BIOLOGY, 8);
        teachersPerSubjectMap.put(AcademicConstants.CHEMISTRY, 7);
        teachersPerSubjectMap.put(AcademicConstants.CLASSICAL_CIV, 2);
        teachersPerSubjectMap.put(AcademicConstants.COMPUTING, 3);
        teachersPerSubjectMap.put(AcademicConstants.DESIGN_AND_T, 4);
        teachersPerSubjectMap.put(AcademicConstants.DRAMA, 5); // ???
        teachersPerSubjectMap.put(AcademicConstants.ECONOMICS, 3);
        teachersPerSubjectMap.put(AcademicConstants.ENGLISH, 10);
        teachersPerSubjectMap.put(AcademicConstants.FRENCH, 3);
        teachersPerSubjectMap.put(AcademicConstants.FORM_PERIOD, 60);
        teachersPerSubjectMap.put(AcademicConstants.GAMES, 10);
        teachersPerSubjectMap.put(AcademicConstants.GEOGRAPHY, 5);
        teachersPerSubjectMap.put(AcademicConstants.GERMAN, 6);
        teachersPerSubjectMap.put(AcademicConstants.GP, 2);
        teachersPerSubjectMap.put(AcademicConstants.HISTORY, 5);
        teachersPerSubjectMap.put(AcademicConstants.LATIN, 2);
        teachersPerSubjectMap.put(AcademicConstants.LEARNING_DEVELOPMENT, 10);
        teachersPerSubjectMap.put(AcademicConstants.MATHS, 15);
        teachersPerSubjectMap.put(AcademicConstants.MUSIC, 3);
        teachersPerSubjectMap.put(AcademicConstants.PE, 8);
        teachersPerSubjectMap.put(AcademicConstants.PE_AS_AN_OPTION, 8);
        teachersPerSubjectMap.put(AcademicConstants.PHILOSOPHY, 2);
        teachersPerSubjectMap.put(AcademicConstants.PHYSICS, 8);
        teachersPerSubjectMap.put(AcademicConstants.PRIVATE_STUDY, 30); // ??
        teachersPerSubjectMap.put(AcademicConstants.RS, 5);
    }

    /**
     * Used by {@link WorkTaskTypeConcurrencyLimitFunction}
     */
    public static void compileRoomsPerSubjectMap(Map<String, Integer> roomsPerSubjectMap) {
        roomsPerSubjectMap.put(AcademicConstants.ART, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.BIOLOGY, 5); // 5
        roomsPerSubjectMap.put(AcademicConstants.CHEMISTRY, 5); // 5
        roomsPerSubjectMap.put(AcademicConstants.CLASSICAL_CIV, 3); // 2
        roomsPerSubjectMap.put(AcademicConstants.COMPUTING, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.DESIGN_AND_T, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.DRAMA, 5); // ??
        roomsPerSubjectMap.put(AcademicConstants.ECONOMICS, 3); // 2
        roomsPerSubjectMap.put(AcademicConstants.ENGLISH, 6); // 6
        roomsPerSubjectMap.put(AcademicConstants.FRENCH, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.FORM_PERIOD, 60); // 3
        roomsPerSubjectMap.put(AcademicConstants.GAMES, 10); // 3
        roomsPerSubjectMap.put(AcademicConstants.GEOGRAPHY, 5); // 4
        roomsPerSubjectMap.put(AcademicConstants.GERMAN, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.GP, 3); // 2
        roomsPerSubjectMap.put(AcademicConstants.HISTORY, 5); // 4
        roomsPerSubjectMap.put(AcademicConstants.LATIN, 3); // 3
        roomsPerSubjectMap.put(AcademicConstants.LEARNING_DEVELOPMENT, 10); // 10
        roomsPerSubjectMap.put(AcademicConstants.MATHS, 7); // 7
        roomsPerSubjectMap.put(AcademicConstants.MUSIC, 4); // 3
        roomsPerSubjectMap.put(AcademicConstants.PE, 5); // 5
        roomsPerSubjectMap.put(AcademicConstants.PE_AS_AN_OPTION, 5); // 5
        roomsPerSubjectMap.put(AcademicConstants.PHILOSOPHY, 3); // 2
        roomsPerSubjectMap.put(AcademicConstants.PHYSICS, 5); // 5
        roomsPerSubjectMap.put(AcademicConstants.PRIVATE_STUDY, 30); // ??
        roomsPerSubjectMap.put(AcademicConstants.RS, 5); // 3
    }



    /*
    *
Here is a list of departments and how many rooms they have.  If a room is too small for a KS3 class I have put it in as 0.5 but smaller KS4 groups can fit in them.

Art                                      2.5
Biology                               4.5
Chemistry                           5
Computing                          3
DT                                       3 + food tech for years 7 and 8
Economics/Politics              2.5
English                                5
French                                 2 + 0.5 shared with German
German                               2 + 0.5 shared with French
Geography                          3.5
History                                 4
Latin/Classics                      2.5
Maths                                   6.5
Music                                   1 + L21 + various rooms for 6th form
PE (academic)                     1
Physics                                5
PSHE                                   1
RS/Philiosophy                    3
    *
    * */
}
