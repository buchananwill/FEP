package com.futuredyme.ServiceLayers.V2.Services.Tenancy;

import org.springframework.scheduling.annotation.Async;

public interface DatabaseTemplateBootstrapper {

    @Async
    void initializeDatabase(TargetTemplateNode targetTemplateNode);

}
