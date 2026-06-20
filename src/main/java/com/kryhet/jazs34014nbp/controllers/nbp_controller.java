package com.kryhet.jazs34014nbp.controllers;

import com.kryhet.jazs34014nbp.model.NbpExchangeRateQuery;
import com.kryhet.jazs34014nbp.services.nbp_service;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDate;

@RestController
@RequestMapping("/nbp")
public class nbp_controller {
    private final nbp_service nbpService;

    public nbp_controller(nbp_service nbpService) {
        this.nbpService = nbpService;
    }

    @GetMapping("/average")
    public ResponseEntity<NbpExchangeRateQuery> getAverageNbpExchangeRate(
            @RequestParam String currency,
            @Parameter(description = "Format: YYYY-MM-DD", example = "2026-05-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Format: YYYY-MM-DD", example = "2026-06-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(nbpService.calculateAverageExchangeRate(currency, startDate, endDate));
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<Void> handleNbpNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(HttpClientErrorException.BadRequest.class)
    public ResponseEntity<Void> handleNbpBadRequest() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleIllegalArgumentException() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}
