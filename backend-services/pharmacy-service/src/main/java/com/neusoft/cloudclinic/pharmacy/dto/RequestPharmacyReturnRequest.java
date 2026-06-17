package com.neusoft.cloudclinic.pharmacy.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestPharmacyReturnRequest(@NotBlank String reason) {
}
