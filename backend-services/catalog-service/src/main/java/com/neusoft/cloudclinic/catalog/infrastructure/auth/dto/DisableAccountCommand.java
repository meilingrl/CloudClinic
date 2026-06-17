package com.neusoft.cloudclinic.catalog.infrastructure.auth.dto;

public record DisableAccountCommand(String reason, String tenant) {
}
