package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.OrganizationsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/graphs/organizations")
public class OrganizationController {

    public static final List<String> EQUALITY_COMPARISON_OPERATORS = List.of("<", "<=", "=", ">=", ">");
    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final OrganizationsService organizationsService;

    public OrganizationController(WorkTaskTypeRepository workTaskTypeRepository, OrganizationsService organizationsService) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.organizationsService = organizationsService;
    }

    @GetMapping
    public ResponseEntity<GraphDto<OrganizationDto>> getOrganizations() {
        GraphDto<OrganizationDto> graphDto = organizationsService.getGraphDto();
        return ResponseEntity.ok(graphDto);
    }

    @GetMapping(value = "/types")
    public ResponseEntity<List<OrganizationTypeDto>> getOrganizationTypes(
            @RequestParam(value = "parentTypeId") Long parentTypeId,
            @RequestParam(value = "depth") Optional<Integer> depth,
            @RequestParam(value = "depthOp", defaultValue = "=") String depthOp) {

        // Validate the depthOp parameter
        if (!EQUALITY_COMPARISON_OPERATORS.contains(depthOp)) {
            return ResponseEntity.badRequest().body(null); // Or handle invalid depthOp more gracefully
        }

        // Example call to service method with depth and depthOp parameters
        // You would implement the logic to handle different depth operations in your service
        List<OrganizationTypeDto> result = organizationsService.getTypesWithDepthCondition(parentTypeId, depth, depthOp);

        return ResponseEntity.ok(result);
    }



    @GetMapping(value = "/{organizationTypeName}")
    public ResponseEntity<GraphDto<OrganizationDto>> getOrganizations(@PathVariable String organizationTypeName) {
        GraphDto<OrganizationDto> graphDto = organizationsService.getGraphDto(organizationTypeName);
        return ResponseEntity.ok(graphDto);
    }

    @PutMapping
    public ResponseEntity<GraphDto<OrganizationDto>> putOrganizations(@RequestBody GraphDtoPutRequestBody<OrganizationDto> organizationGraphDto) {
        GraphDto<OrganizationDto> graphDto = organizationsService.putGraphDto(organizationGraphDto);
        return ResponseEntity.ok(graphDto);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteOrganizations(@RequestBody List<Long> nodeIds) {
        try {
            organizationsService.deleteNodes(nodeIds);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok("Success");
    }
    @DeleteMapping(value = "/relationships")
    public ResponseEntity<String> deleteLinkOrganizations(@RequestBody List<Long> linkIds) {
        try {
            organizationsService.deleteClosures(linkIds);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok("Success");
    }

}
