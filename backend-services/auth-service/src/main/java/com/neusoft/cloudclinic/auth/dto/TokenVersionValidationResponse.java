package com.neusoft.cloudclinic.auth.dto;

public record TokenVersionValidationResponse(
        Long accountId,
        String accountStatus,
        long permissionsVersion,
        long tokenVersion) {
}
