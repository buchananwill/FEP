package com.futuredyme.Sandbox;

import com.futuredyme.ServiceLayers.V2.ApiV2;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;

@RestController
@RequestMapping(ApiV2.API_V_2 + "cookieTest")
public class CookieTestController {

    @GetMapping
    public ResponseEntity<?> getTest(HttpServletRequest request) throws IOException {
        // Get request headers
        StringBuilder headers = new StringBuilder();
        request.getHeaderNames().asIterator().forEachRemaining(header ->
                headers.append(header).append(": ").append(request.getHeader(header)).append("\n")
        );

        // Get request body
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line).append("\n");
            }
        }

        // Log full request
        String fullRequest = "Headers:\n" + headers + "\nBody:\n" + body;
        System.out.println(fullRequest);  // You can also use a logger

        return ResponseEntity.ok().build();
    }

}
