package com.carinsurance.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record QuoteRequest(
        @Min(17) @Max(90) int driverAge,
        @Min(1000) double vehicleValue,
        @Min(1000) int annualMileage,
        @Min(0) @Max(20) int noClaimsYears,
        @Min(0) @Max(9) int claimsCount,
        @NotNull CoverLevel coverLevel,
        @NotNull ParkingType parkingType
) {
}
