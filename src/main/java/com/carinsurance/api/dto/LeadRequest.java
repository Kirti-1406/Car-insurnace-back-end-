package com.carinsurance.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LeadRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank String phone,
        int driverAge,
        double vehicleValue,
        int annualMileage,
        int noClaimsYears,
        int claimsCount,
        @NotNull CoverLevel coverLevel,
        @NotNull ParkingType parkingType
) {
    public QuoteRequest toQuoteRequest() {
        return new QuoteRequest(
                driverAge,
                vehicleValue,
                annualMileage,
                noClaimsYears,
                claimsCount,
                coverLevel,
                parkingType
        );
    }
}
