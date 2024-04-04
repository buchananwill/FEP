package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.Parameterized.IntersectionTableRequestBody;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.NewProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleAvailabilityDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.ServiceLayers.Services.Generic.ProviderRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/providers")
public class ProviderRoleController {
    
    private final ProviderRoleService providerRoleService;

    public ProviderRoleController(ProviderRoleService providerRoleService) {
        this.providerRoleService = providerRoleService;
    }

    @GetMapping(value = "/teachers")
    public List<ProviderRoleDto> getAllTeachers() {
        return providerRoleService.getAllTeachers();
    }

    @GetMapping(value = "/teachers/{teacherId}/availability")
    public List<ProviderRoleAvailabilityDto> getProviderAvailability(@PathVariable Long teacherId) {
        return providerRoleService.getProviderAvailability(teacherId);
    }
    @PutMapping(value = "/teachers/availabilities")
    public List<ProviderRoleAvailabilityDto> putProviderAvailabilities(@RequestBody List<ProviderRoleAvailabilityDto> providerRoleAvailabilityDtoList) {
        return providerRoleService.putProviderAvailabilities(providerRoleAvailabilityDtoList);
    }

    @PatchMapping(value = "/teachers")
    public List<ProviderRoleDto> patchProviderRoles(@RequestBody List<ProviderRoleDto> providerRoleDtos) {
        return providerRoleService.patchProviderRoles(providerRoleDtos);
    }

    @PostMapping(value = "/teachers")
    public ProviderRoleDto createTeacher(@RequestBody NewProviderRoleDto providerRoleDto) {
        return providerRoleService.createTeacher(providerRoleDto);
    }

    @PostMapping(value = "/workTaskCompetencies/intersectionTable")
    public ResponseEntity<Map<Long, List<ProviderRoleTypeWorkTaskTypeSuitabilityDto>>> getWorkTaskCompetenciesByIntersectionTableBodyRequest(@RequestBody IntersectionTableRequestBody<Long, Long> partyIdWorkTaskTypeIdRequest) {
        return ResponseEntity.ok(providerRoleService.getProviderRoleTypeWorkTaskTypeSuitabilityByIntersection(partyIdWorkTaskTypeIdRequest.idListTypeT(), partyIdWorkTaskTypeIdRequest.idListTypeU()));
    }

    @PatchMapping(value = "/workTaskTypeSuitabilityRatings")
    public ResponseEntity<List<ProviderRoleTypeWorkTaskTypeSuitabilityDto>> patchProviderRoleTypeWorkTaskTypSuitabilityRatings(@RequestBody List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> providerRoleTypeWorkTaskTypeSuitabilityDtos){
        return ResponseEntity.ok(providerRoleService.patchProviderRoleSuitabilityList(providerRoleTypeWorkTaskTypeSuitabilityDtos));
    }

}
