package com.futuredyme.Sandbox;

import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import io.jsonwebtoken.Claims;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.io.IOException;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "cookieTest")
public class CookieTestController {

    @PersistenceContext
    private final EntityManager entityManager;

    private final Bucket bucket;



    public CookieTestController(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.bucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(60).refillGreedy(1, Duration.ofSeconds(1)))
                .build();
    }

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

    @GetMapping("/schemaName/{schemaName}")
    public ResponseEntity<Boolean> getSchemaNameExists(@PathVariable String schemaName) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }

        String sql = "SELECT schema_name FROM information_schema.schemata WHERE schema_name = :schemaName";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("schemaName", schemaName);

        List<?> result = query.getResultList();

        System.out.println(result);

        return ResponseEntity.ok(!result.isEmpty());
    }


}
