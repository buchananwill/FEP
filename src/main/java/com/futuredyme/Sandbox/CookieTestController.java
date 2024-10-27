package com.futuredyme.Sandbox;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping(ApiV2.API_V_2 + "cookieTest")
public class CookieTestController {

    @GetMapping
    public ResponseEntity<?> getTest(HttpServletRequest request) throws IOException {


        String authorization = request.getHeader("authorization");
        if (authorization != null) {
            Claims claims = JwtUtil.extractClaims(authorization.split(" ")[1].trim());

            System.out.println(claims);

            String schemaName = claims.get("schemaName", String.class);
            System.out.println(schemaName);
        }

        return ResponseEntity.ok().build();
    }

}
