package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.*;
import com.futuredyme.ServiceLayers.Dto.Workshop.ProviderAvailabilityDto;
import com.futuredyme.ServiceLayers.Services.Generic.ProviderRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public List<ProviderAvailabilityDto> getProviderAvailability(@PathVariable Long teacherId) {
        return providerRoleService.getProviderAvailability(teacherId);
    }
    @PutMapping(value = "/teachers/availabilities")
    public List<ProviderAvailabilityDto> putProviderAvailabilities(@RequestBody List<ProviderAvailabilityDto> providerAvailabilityDtoList) {
        return providerRoleService.putProviderAvailabilities(providerAvailabilityDtoList);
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
    public ResponseEntity<IdReferencedIntersectionTableDto<Long, WorkTaskCompetencyDto>> getWorkTaskCompetenciesByIntersectionTableBodyRequest(@RequestBody IntersectionTableRequestBody<Long, Long> providerRoleIdWorkTaskTypeIdRequest) {
        return ResponseEntity.ok(providerRoleService.getWorkTaskCompetenciesByIntersection(providerRoleIdWorkTaskTypeIdRequest.idListTypeT(), providerRoleIdWorkTaskTypeIdRequest.idListTypeU()));
    }

}
