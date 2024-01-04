package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import com.futuredyme.Sandbox.JuddGenerators.*;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Component
@Profile("init")
public class MasterInitializer {

    private final RmMechanicGenerator rmMechanicGenerator;



    public MasterInitializer(RmMechanicGenerator rmMechanicGenerator) {


        this.rmMechanicGenerator = rmMechanicGenerator;
    }

    @PostConstruct
    public void init() {
//        this.initializeTypes.run();
//        this.juddTimetableConstants.run();
//        this.juddCoursePresets.run();
//        this.juddTeachersGenerator.run();
//        this.juddVenueAssetCreation.run();
//        this.juddStudentsGenerator.run();
    }





}
