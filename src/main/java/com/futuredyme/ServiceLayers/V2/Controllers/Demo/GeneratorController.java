package com.futuredyme.ServiceLayers.V2.Controllers.Demo;

import com.futuredyme.Dto.Bespoke.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Sandbox.GeneratorsV2.GeneratorService;
import com.futuredyme.Sandbox.GeneratorsV2.JuddStudentsGeneratorV2;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = ApiV2.API_V_2 + "/generate")
public class GeneratorController {

    private final JuddStudentsGeneratorV2 juddStudentsGeneratorV2;

    private final GeneratorService generatorService;

    private static final Logger logger = LoggerFactory.getLogger(GeneratorController.class);
    public GeneratorController(JuddStudentsGeneratorV2 juddStudentsGeneratorV2, GeneratorService generatorService) {
        this.juddStudentsGeneratorV2 = juddStudentsGeneratorV2;
        this.generatorService = generatorService;
    }

    @PostMapping("/studentsWithCarouselOrders")
    public ResponseEntity<List<UserRoleDto>> generateStudentsWithCarouselOrders(@RequestParam Long knowledgeLevelSeriesId, @RequestParam Integer levelOrdinal, @RequestParam Integer howMany, @RequestBody Map<String, Integer> itemFrequencyMap) {
        try {
        return ResponseEntity.ok(juddStudentsGeneratorV2.generateYearGroup(
                levelOrdinal,
                knowledgeLevelSeriesId,
                itemFrequencyMap,
                howMany
                ));
        } catch (Exception e) {
            logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/providerRoles")
    public ResponseEntity<List<ProviderRoleDto>> generateProviderRoles(@RequestBody BulkRepeatPostRequest<ProviderRolePostRequest> request) {
        try {
            return ResponseEntity.ok(generatorService.generateProviderRoles(request));
        } catch (Exception e) {
            logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/assetRoles")
    public ResponseEntity<List<AssetRoleDto>> generateAssetRoles(@RequestBody BulkRepeatPostRequest<AssetRolePostRequest> request) {
        try {
            return ResponseEntity.ok(generatorService.generateAssetRoles(request));
        } catch (Exception e) {
            logger.error(e.getMessage() + Arrays.toString(e.getStackTrace()));
            return ResponseEntity.internalServerError().build();
        }
    }




}
