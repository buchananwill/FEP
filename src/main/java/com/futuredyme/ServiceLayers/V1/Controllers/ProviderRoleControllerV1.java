package com.futuredyme.ServiceLayers.V1.Controllers;

import com.futuredyme.Dto.Bespoke.NewProviderRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.ServiceLayers.V1.Services.ProviderRoleServiceV1;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/providers")
public class ProviderRoleControllerV1 {
    
    private final ProviderRoleServiceV1 providerRoleService;

    public ProviderRoleControllerV1(ProviderRoleServiceV1 providerRoleServiceV1) {
        this.providerRoleService = providerRoleServiceV1;
    }



    @PostMapping(value = "/teachers")
    public ProviderRoleDto createTeacher(@RequestBody NewProviderRoleDto providerRoleDto) {
        return providerRoleService.createTeacher(providerRoleDto);
    }


}
