package ua.opnu.labwork2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/service")
public class ActuatorController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> getServiceInfo() {
        return ResponseEntity.ok(Map.of(
            "name",              "Delivery Order Management Service",
            "version",           "3.0.0",
            "author",            "Копитін Ілля",
            "healthEndpoint",    "/actuator/health",
            "metricsEndpoint",   "/actuator/metrics",
            "prometheusEndpoint","/actuator/prometheus"
        ));
    }
}
