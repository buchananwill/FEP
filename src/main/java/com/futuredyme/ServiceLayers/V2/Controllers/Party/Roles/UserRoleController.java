package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.HierarchyEnrollmentRequest;
import com.futuredyme.Dto.WorkProjectSeriesEnrollmentDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/userRoles")
public class UserRoleController  {

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }


    @PostMapping("/enrollInHierarchy")
    public ResponseEntity<List<WorkProjectSeriesEnrollmentDto>> enrollInHierarchy(@RequestBody HierarchyEnrollmentRequest request) {
        return ResponseEntity.ok(userRoleService.enrollUsersInHierarchy(request));
    }

}
