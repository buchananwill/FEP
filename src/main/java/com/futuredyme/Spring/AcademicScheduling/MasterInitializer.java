package com.futuredyme.Spring.AcademicScheduling;

import com.futuredyme.Sandbox.*;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Component
@Profile("init")
public class MasterInitializer {


    private final CoreTypes coreTypes;
    private final JuddCoursePresets juddCoursePresets;
    private final JuddTeachersGenerator juddTeachersGenerator;
    private final JuddVenueAssetCreation juddVenueAssetCreation;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final JuddTimetableConstants juddTimetableConstants;



    public MasterInitializer(CoreTypes coreTypes, JuddCoursePresets juddCoursePresets, JuddTeachersGenerator juddTeachersGenerator, JuddVenueAssetCreation juddVenueAssetCreation, JuddStudentsGenerator juddStudentsGenerator, JuddTimetableConstants juddTimetableConstants) {

        this.coreTypes = coreTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddTeachersGenerator = juddTeachersGenerator;
        this.juddVenueAssetCreation = juddVenueAssetCreation;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.juddTimetableConstants = juddTimetableConstants;


    }

    @PostConstruct
    public void init() {
        this.coreTypes.run();
        this.juddTimetableConstants.run();
        this.juddCoursePresets.run();
        this.juddTeachersGenerator.run();
        this.juddVenueAssetCreation.run();
        this.juddStudentsGenerator.run();
    }





}
