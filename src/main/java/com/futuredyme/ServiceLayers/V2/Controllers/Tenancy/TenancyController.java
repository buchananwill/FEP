package com.futuredyme.ServiceLayers.V2.Controllers.Tenancy;

import com.futuredyme.Dto.*;
import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.FlywayOperation;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init.InitDataPipelineService;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.TenancyService;
import io.github.bucket4j.Bucket;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping(ApiV2.API_V_2 + "/tenancy")
public class TenancyController {


    private final Bucket bucket;

    private final TenancyService tenancyService;
    private final InitDataPipelineService initDataPipelineService;


    public TenancyController(TenancyService tenancyService, InitDataPipelineService initDataPipelineService) {
        this.tenancyService = tenancyService;

        this.bucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(60).refillGreedy(1, Duration.ofSeconds(1)))
                .build();
        this.initDataPipelineService = initDataPipelineService;
    }

    @GetMapping("/checkSchemaNameAvailable/{schemaName}")
    public ResponseEntity<Boolean> checkSchemaNameAvailable(@PathVariable String schemaName) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        return ResponseEntity.ok(tenancyService.checkSchemaNameAvailable(schemaName));
    }

    @PostMapping("/create-schema")
    public ResponseEntity<TenancyDto> createSchema(@RequestBody SchemaRequestDto schemaName) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } else {
            boolean validSchemaName = tenancyService.checkSchemaNameAvailable(schemaName.schemaName());
            if (!validSchemaName) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
        }

        TenancyDto tenancyDto = tenancyService.createSchema(schemaName);
        return ResponseEntity.status(HttpStatus.CREATED).body(tenancyDto);
    }

    @PostMapping("/migrate")
    public ResponseEntity<String> migrateSchema(@RequestBody FlywayOperationRequest operationRequest) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } else {
            CompletableFuture<Boolean> completableFutureFlyway = tenancyService.performFlywayOperations(operationRequest);
            CompletableFuture<Boolean> completableFutureSession = completableFutureFlyway.thenCompose((outcome) -> {
                if (outcome) {
                    return tenancyService.resetSession();
                } else {
                    return CompletableFuture.completedFuture(false);
                }
            });
            completableFutureSession.thenAccept((outcome) -> {
                log.info(outcome.toString());
                if (outcome && operationRequest.targetTemplateId() != null && Set.of(FlywayOperation.BASELINE, FlywayOperation.CLEAN).contains(operationRequest.beginWith())) {
                    tenancyService.setTenancyBaseline(null);
                    tenancyService.setTenancyTargetTemplate(operationRequest.targetTemplateId());
                    initDataPipelineService.processInitialization(operationRequest.targetTemplateId(), tenancyService::setTenancyBaseline);
                }
            });
            return ResponseEntity.status(HttpStatus.CREATED).body("Migration begun to latest version.");
        }
    }
    @PostMapping("/re-initialize")
    public ResponseEntity<String> reInitializeSchema(@RequestBody Long targetTemplateId) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } else {
            CompletableFuture<Boolean> completableFutureFlyway = tenancyService.truncateAllTables();
            CompletableFuture<Boolean> completableFutureSession = completableFutureFlyway.thenCompose((outcome) -> {
                if (outcome) {
                    return tenancyService.resetSession();
                } else {
                    return CompletableFuture.completedFuture(false);
                }
            });
            completableFutureSession.thenAccept((outcome) -> {
                log.info(outcome.toString());
                if (outcome && targetTemplateId != null) {
                    initDataPipelineService.processInitialization(targetTemplateId, tenancyService::setTenancyBaseline);
                }
            });
            return ResponseEntity.status(HttpStatus.CREATED).body("Re-initialization begun.");
        }
    }

    @GetMapping("/initialization-status")
    public ResponseEntity<TemplateProgress> getTemplateInitializationProgress() {
        return ResponseEntity.ok(tenancyService.getTemplateProgress());
    }


    @PostMapping("/initializeFromTemplate/{targetTemplateId}")
    public ResponseEntity<String> initializeFromTemplates(@PathVariable Long targetTemplateId) {
        initDataPipelineService.processInitialization(targetTemplateId, tenancyService::setTenancyBaseline);
        return ResponseEntity.status(HttpStatus.CREATED).body("Initializing");
    }

    @GetMapping
    public ResponseEntity<TenancyDto> getTenancy(HttpServletRequest request) {
        String authorization = request.getHeader("authorization");
        if (authorization != null) {
            Claims claims = JwtUtil.extractAccessClaims(authorization.split(" ")[1].trim());
            String email = claims.get("email", String.class);
            TenancyDto tenancyDto = tenancyService.getTenancy(email);
            return ResponseEntity.status(HttpStatus.CREATED).body(tenancyDto);
        } else {
            log.info("Unauthorized tenancy request");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/retrieve-schema")
    public ResponseEntity<SchemaAccessTokenDto> generateJwt(@RequestBody String email) {
        return ResponseEntity.ok((tenancyService.createSchemaAccessJwt(email)));
    }


    @PostMapping("/refresh")
    public ResponseEntity<SchemaAccessTokenDto> refreshAccessToken(@RequestHeader("Authorization") String refreshTokenHeader) {
        String refreshToken = refreshTokenHeader.replace("Bearer ", "");

        return ResponseEntity.status(HttpStatus.CREATED).body(tenancyService.redeemRefreshToken(refreshToken));
    }

}
