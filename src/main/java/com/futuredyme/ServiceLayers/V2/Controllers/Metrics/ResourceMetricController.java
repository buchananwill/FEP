package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.ProviderRoleResourceMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/resourceMetrics")
public class ResourceMetricController {

    private final Logger logger = LoggerFactory.getLogger(ResourceMetricController.class);

    private final ProviderRoleResourceMetricService providerRoleResourceMetricService;

    public ResourceMetricController(ProviderRoleResourceMetricService providerRoleResourceMetricService) {
        this.providerRoleResourceMetricService = providerRoleResourceMetricService;
    }

    @GetMapping("/providerRoles")
    public ResponseEntity<BuildMetricDto> getProviderRoleResourceAnalysis(@RequestParam Long cycleId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> ResponseEntity.ok(providerRoleResourceMetricService.performProviderRoleTestBuild(cycleId)),
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
/*
 // Not enough memory to run the entire school! Too many irrelevant data points to map.
    @GetMapping("/mixedInteger")
    public ResponseEntity<String> getMixedIntegerAnalysis(@RequestParam Long cycleId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    providerRoleResourceMetricService.performIntegerTaskWorkerRoomDayTest(cycleId);
                    return ResponseEntity.ok("Success!"
                    );
                },
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }
 */
}
