package com.neusoft.cloudclinic.ops.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cloudclinic.ops")
public class OpsTargetProperties {

    @Valid
    private List<Target> targets = new ArrayList<>();

    public List<Target> getTargets() {
        return targets;
    }

    public void setTargets(List<Target> targets) {
        this.targets = targets == null ? new ArrayList<>() : targets;
    }

    public static class Target {
        @NotBlank
        private String serviceName;
        @NotBlank
        private String baseUrl;
        private String opsBasePath;
        private boolean enabled = true;

        public String getServiceName() {
            return serviceName;
        }

        public void setServiceName(String serviceName) {
            this.serviceName = serviceName;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getOpsBasePath() {
            if (opsBasePath != null && !opsBasePath.isBlank()) {
                return opsBasePath;
            }
            String serviceSegment = serviceName.replace("-service", "");
            return "/api/internal/" + serviceSegment + "/ops";
        }

        public void setOpsBasePath(String opsBasePath) {
            this.opsBasePath = opsBasePath;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
