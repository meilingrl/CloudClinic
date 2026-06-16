package com.neusoft.cloudclinic.common.controller;

import com.neusoft.cloudclinic.common.api.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Common")
@RestController
@RequestMapping("/api")
public class HealthController {

    private final Environment environment;
    private final String applicationName;

    public HealthController(Environment environment, @Value("${spring.application.name}") String applicationName) {
        this.environment = environment;
        this.applicationName = applicationName;
    }

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("application", applicationName);
        data.put("status", "UP");
        data.put("time", Instant.now());
        data.put("profiles", Arrays.asList(environment.getActiveProfiles()));
        return Result.success(data);
    }
}
