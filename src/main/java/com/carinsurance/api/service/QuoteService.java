package com.carinsurance.api.service;

import com.carinsurance.api.dto.CoverLevel;
import com.carinsurance.api.dto.LeadRequest;
import com.carinsurance.api.dto.ParkingType;
import com.carinsurance.api.dto.QuoteRequest;
import com.carinsurance.api.dto.QuoteResponse;
import com.carinsurance.api.dto.SavedQuote;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class QuoteService {
    private final List<SavedQuote> savedQuotes = Collections.synchronizedList(new ArrayList<>());

    public QuoteResponse calculate(QuoteRequest request) {
        double basePremium = 430.0;
        double ageFactor = request.driverAge() < 25 ? 1.5 : request.driverAge() > 70 ? 1.25 : 1.0;
        double mileageFactor = request.annualMileage() > 15000 ? 1.22 : request.annualMileage() > 10000 ? 1.1 : 1.0;
        double claimFactor = 1.0 + Math.min(request.claimsCount(), 4) * 0.18;
        double valueFactor = 1.0 + Math.max(request.vehicleValue() - 10000, 0) / 85000;
        double coverFactor = coverFactor(request.coverLevel());
        double parkingFactor = parkingFactor(request.parkingType());
        double discountRate = Math.min(request.noClaimsYears() * 0.045, 0.32);

        double beforeDiscount = basePremium * ageFactor * mileageFactor * claimFactor * valueFactor * coverFactor * parkingFactor;
        double discountAmount = beforeDiscount * discountRate;
        double annual = Math.max(280.0, beforeDiscount - discountAmount);
        double monthly = annual / 12.0;
        double riskScore = ageFactor * mileageFactor * claimFactor * parkingFactor;

        return new QuoteResponse(
                round(annual),
                round(monthly),
                riskBand(riskScore),
                round(discountAmount),
                referenceNumber()
        );
    }

    public QuoteResponse save(LeadRequest request) {
        QuoteResponse quote = calculate(request.toQuoteRequest());
        savedQuotes.add(new SavedQuote(
                quote.referenceNumber(),
                request.fullName(),
                request.email(),
                request.phone(),
                quote.annualPremium(),
                quote.monthlyPremium(),
                quote.riskBand(),
                quote.discountAmount(),
                LocalDateTime.now()
        ));
        return quote;
    }

    public List<SavedQuote> findSavedQuotes() {
        synchronized (savedQuotes) {
            List<SavedQuote> copy = new ArrayList<>(savedQuotes);
            Collections.reverse(copy);
            return copy;
        }
    }

    public int savedQuoteCount() {
        return savedQuotes.size();
    }

    private double coverFactor(CoverLevel level) {
        return switch (level) {
            case ESSENTIAL -> 0.85;
            case COMPREHENSIVE -> 1.0;
            case PREMIUM -> 1.22;
        };
    }

    private double parkingFactor(ParkingType parkingType) {
        return switch (parkingType) {
            case GARAGE -> 0.94;
            case DRIVEWAY -> 1.0;
            case STREET -> 1.1;
        };
    }

    private String riskBand(double riskScore) {
        if (riskScore < 1.12) {
            return "Low risk";
        }
        if (riskScore < 1.45) {
            return "Standard risk";
        }
        return "Review required";
    }

    private String referenceNumber() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "CI-" + Year.now().getValue() + "-" + suffix;
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}