package com.futuredyme.ServiceLayers.V2.Aspects;

import com.futuredyme.Dto.Interfaces.IntersectionDto;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

@Aspect
@Component
public class ResourceValidationAspect {

    private final HttpServletRequest request;

    public ResourceValidationAspect(HttpServletRequest request) {
        this.request = request;
    }

    @Pointcut("@annotation(ValidateResourceMatch)")
    public void validateResourceMatchMethods() {}

    @Before("validateResourceMatchMethods() && args(dto,..)")
    public void validateResourceMatch(JoinPoint joinPoint, Object dto) throws Throwable {
        // Extract path variables from the request
        Map<String, String> pathVariables = (Map<String, String>) request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);

        // Perform your validation logic here
        // For example:
        if (dto instanceof IntersectionDto<?,?> intersectionDto) {
            String expectedGroupId = pathVariables.get("groupId");
            if (!intersectionDto.getIdEntityA().equals(expectedGroupId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "DTO groupId does not match URI groupId");
            }
        }
    }
}
