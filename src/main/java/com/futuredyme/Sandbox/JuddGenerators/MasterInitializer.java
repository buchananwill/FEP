package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Component
@Profile("init")
public class MasterInitializer {


    private final InitializeTypes initializeTypes;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddTeachersGenerator juddTeachersGenerator;
    private final JuddVenueAssetCreation juddVenueAssetCreation;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final JuddTimetableConstants juddTimetableConstants;



    public MasterInitializer(InitializeTypes initializeTypes, JuddCourseGenerator juddCoursePresets, JuddTeachersGenerator juddTeachersGenerator, JuddVenueAssetCreation juddVenueAssetCreation, JuddStudentsGenerator juddStudentsGenerator, JuddTimetableConstants juddTimetableConstants) {

        this.initializeTypes = initializeTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddTeachersGenerator = juddTeachersGenerator;
        this.juddVenueAssetCreation = juddVenueAssetCreation;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.juddTimetableConstants = juddTimetableConstants;


    }

    @PostConstruct
    public void init() {
        this.initializeTypes.run();
        this.juddTimetableConstants.run();
        this.juddCoursePresets.run();
        this.juddTeachersGenerator.run();
        this.juddVenueAssetCreation.run();
        this.juddStudentsGenerator.run();
    }





}
