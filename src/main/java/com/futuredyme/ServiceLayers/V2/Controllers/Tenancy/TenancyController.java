package com.futuredyme.ServiceLayers.V2.Controllers.Tenancy;

import com.futuredyme.Dto.FlywayOperationRequest;
import com.futuredyme.Dto.SchemaAccessTokenDto;
import com.futuredyme.Dto.SchemaRequestDto;
import com.futuredyme.Dto.TenancyDto;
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

import java.nio.file.AccessDeniedException;
import java.time.Duration;
import java.util.Set;

import static com.futuredyme.ServiceLayers.Security.JwtSchemaFilter.SCHEMA_NAME_CLAIM;

@Slf4j
@RestController
@RequestMapping(ApiV2.API_V_2 + "/tenancy")
public class TenancyController {

    public static final String CREATE_SCHEMA_KEY = "CREATE_SCHEMA_KEY";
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
    public ResponseEntity<String> migrateSchema(HttpServletRequest request, @RequestBody FlywayOperationRequest operationRequest) throws AccessDeniedException {
        String schemaName = operationRequest.schemaName();
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } else {
            String authorization = request.getHeader("authorization");
            if (authorization != null) {
                Claims claims = JwtUtil.extractClaims(authorization.split(" ")[1].trim());
                String schemaNameFromClaim = claims.get(SCHEMA_NAME_CLAIM, String.class);
                if (schemaNameFromClaim.equals(schemaName)) {
//                    CompletableFuture<Boolean> completableFuture = tenancyService.performFlywayOperations(operationRequest);
                    Boolean outcome = tenancyService.performFlywayOperations(operationRequest);
//                    completableFuture.thenAccept((outcome) -> {
                    log.info(outcome.toString());
                    if (outcome && operationRequest.targetTemplateId() != null && Set.of(FlywayOperation.BASELINE, FlywayOperation.CLEAN).contains(operationRequest.beginWith())) {
                        initDataPipelineService.processInitialization(operationRequest.targetTemplateId());
                    }
//                    });
                    return ResponseEntity.status(HttpStatus.CREATED).body("Migration begun to latest version.");
                }
            }
        }
        log.info("Unauthenticated schema migration request: {}", schemaName);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(String.format("Claimant not authorized to migrate the requested schema: %s", schemaName));
    }


    @PostMapping("/initializeFromTemplate/{targetTemplateId}")
    public ResponseEntity<String> initializeFromTemplates(@PathVariable Long targetTemplateId) {
        initDataPipelineService.processInitialization(targetTemplateId);
        return ResponseEntity.status(HttpStatus.CREATED).body("Initializing");
    }

    @GetMapping
    public ResponseEntity<TenancyDto> getTenancy(HttpServletRequest request) {
        String authorization = request.getHeader("authorization");
        if (authorization != null) {
            Claims claims = JwtUtil.extractClaims(authorization.split(" ")[1].trim());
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
