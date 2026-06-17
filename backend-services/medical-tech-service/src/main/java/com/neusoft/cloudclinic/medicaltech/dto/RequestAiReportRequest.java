package com.neusoft.cloudclinic.medicaltech.dto;

import java.util.Map;

public record RequestAiReportRequest(Boolean forceDegraded, Map<String, Object> extraInput) {
}
