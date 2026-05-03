package com.carinsurance.api.dto;

public record QuoteResponse(
        double annualPremium,
        double monthlyPremium,
        String riskBand,
        double discountAmount,
        String referenceNumber
) {
}
