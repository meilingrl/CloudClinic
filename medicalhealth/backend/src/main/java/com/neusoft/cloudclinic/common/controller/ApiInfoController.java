package com.neusoft.cloudclinic.common.controller;

import com.neusoft.cloudclinic.common.api.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Common")
@RestController
@RequestMapping("/api")
public class ApiInfoController {

    private static final List<String> MODULES = List.of(
            "common",
            "auth",
            "catalog",
            "patient",
            "registration",
            "consultation",
            "visit",
            "order",
            "treatment",
            "payment",
            "refund",
            "medicaltech",
            "prescription",
            "pharmacy",
            "medicalrecord",
            "archive",
            "ai",
            "quality"
    );

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Map<String, Object> data = Map.of(
                "name", "智慧云脑诊疗平台",
                "version", "0.0.1",
                "modules", MODULES,
                "status", "基础工程骨架已启用"
        );
        return Result.success(data);
    }
}
