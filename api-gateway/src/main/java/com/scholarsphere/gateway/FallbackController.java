package com.scholarsphere.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class FallbackController {

    private ResponseEntity<Map<String, String>> unavailable(
            String service) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "error", service + " is temporarily unavailable",
                    "message", "Please try again later"
                ));
    }

    @RequestMapping("/fallback/auth")
    public ResponseEntity<Map<String, String>> authFallback() {
        return unavailable("Auth Service");
    }

    @RequestMapping("/fallback/content")
    public ResponseEntity<Map<String, String>> contentFallback() {
        return unavailable("Content Service");
    }

    @RequestMapping("/fallback/access")
    public ResponseEntity<Map<String, String>> accessFallback() {
        return unavailable("Access Service");
    }

    @RequestMapping("/fallback/usage")
    public ResponseEntity<Map<String, String>> usageFallback() {
        return unavailable("Usage Service");
    }
}