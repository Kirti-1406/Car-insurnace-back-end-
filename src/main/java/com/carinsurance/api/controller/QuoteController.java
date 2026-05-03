package com.carinsurance.api.controller;

import com.carinsurance.api.dto.LeadRequest;
import com.carinsurance.api.dto.QuoteCountResponse;
import com.carinsurance.api.dto.QuoteRequest;
import com.carinsurance.api.dto.QuoteResponse;
import com.carinsurance.api.dto.SavedQuote;
import com.carinsurance.api.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quotes")
@CrossOrigin(origins = "http://localhost:4200")
public class QuoteController {
    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @GetMapping("/health")
    public String health() {
        return "Car insurance quote API is running";
    }

    @PostMapping("/calculate")
    public QuoteResponse calculate(@Valid @RequestBody QuoteRequest request) {
        return quoteService.calculate(request);
    }

    @PostMapping
    public QuoteResponse createLead(@Valid @RequestBody LeadRequest request) {
        return quoteService.save(request);
    }

    @GetMapping
    public List<SavedQuote> getSavedQuotes() {
        return quoteService.findSavedQuotes();
    }

    @GetMapping("/count")
    public QuoteCountResponse getSavedQuoteCount() {
        return new QuoteCountResponse(quoteService.savedQuoteCount());
    }
}