package com.futuredyme.Sandbox.JuddGenerators;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@Component
@Profile(UPDATE_ACADEMIC)
public class CorrelationMapWrapper {

    private final GenerateOptionCorrelationMap generateOptionCorrelationMap;

    public CorrelationMapWrapper(GenerateOptionCorrelationMap generateOptionCorrelationMap) {
        this.generateOptionCorrelationMap = generateOptionCorrelationMap;
//        generateOptionCorrelationMap.createOptionsAsOrganizationsMap();
    }
}
