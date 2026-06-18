package com.neusoft.cloudclinic.billing.dto;

import jakarta.validation.constraints.Size;

public record ExportSettlementRequest(@Size(max = 32) String exportFormat, String operatorId) {
}
