package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.Dto.Bespoke.Nivo.NivoNetwork;
import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.ProviderRoleResourceMetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/bandwidthGraph")
    public ResponseEntity<NivoNetwork> buildBandwidthGraph(@RequestParam Long providerRoleTypeId) {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    return ResponseEntity.ok(providerRoleResourceMetricService.buildBandwidthGraph(providerRoleTypeId));

                },
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }

    @PostMapping("/doBuild")
    public ResponseEntity<String> doBuild() {
        return AbstractCrudController.processResponseWithErrorHandling(
                () -> {
                    providerRoleResourceMetricService.buildSchedule();
                    return ResponseEntity.ok("Success!");

                },
                (e) -> {
                    logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
                    return ResponseEntity.badRequest().build();
                }
        );
    }


}
