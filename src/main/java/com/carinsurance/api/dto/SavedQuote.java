package com.carinsurance.api.dto;

import java.time.LocalDateTime;

public record SavedQuote(
        String referenceNumber,
        String fullName,
        String email,
        String phone,
        double annualPremium,
        double monthlyPremium,
        String riskBand,
        double discountAmount,
        LocalDateTime savedAt
) {
}