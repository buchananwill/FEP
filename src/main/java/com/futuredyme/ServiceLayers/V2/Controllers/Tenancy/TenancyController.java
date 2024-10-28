package com.futuredyme.ServiceLayers.V2.Controllers.Tenancy;

import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.TenancyService;
import io.github.bucket4j.Bucket;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/tenancy")
public class TenancyController {

    private final Bucket bucket;

    private final TenancyService tenancyService;


    public TenancyController(TenancyService tenancyService) {
        this.tenancyService = tenancyService;

        this.bucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(60).refillGreedy(1, Duration.ofSeconds(1)))
                .build();
    }

    @GetMapping("/checkSchemaNameAvailable/{schemaName}")
    public ResponseEntity<Boolean> checkSchemaNameAvailable(@PathVariable String schemaName) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        return ResponseEntity.ok(tenancyService.checkSchemaNameAvailable(schemaName));
    }
}
