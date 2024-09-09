package com.futuredyme.ServiceLayers.Config;

import com.microsoft.graph.core.requests.BaseGraphRequestAdapter;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.kiota.RequestInformation;
import com.microsoft.kiota.authentication.AnonymousAuthenticationProvider;
import org.springframework.stereotype.Component;

@Component
public class GraphClientBean {


    public GraphServiceClient getGraphServiceClient() {
        return graphServiceClient;
    }

    private final GraphServiceClient graphServiceClient = new GraphServiceClient(new BaseGraphRequestAdapter(new AnonymousAuthenticationProvider()));
}
