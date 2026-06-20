package com.kryhet.jazs34014nbp.services;

import com.kryhet.jazs34014nbp.model.NbpExchangeRateQuery;
import com.kryhet.jazs34014nbp.repositories.NbpExchangeRateQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class nbp_service {
    private final NbpExchangeRateQueryRepository nbpExchangeRateQueryRepository;
    private final RestTemplate restTemplate;
    public nbp_service(NbpExchangeRateQueryRepository nbpExchangeRateQueryRepository, RestTemplate restTemplate) {
        this.nbpExchangeRateQueryRepository = nbpExchangeRateQueryRepository;
        this.restTemplate = restTemplate;
    }

    public NbpExchangeRateQuery calculateAverageExchangeRate(String currency, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        String normalizedCurrency = currency.toUpperCase();
        String nbpApiUrl = "https://api.nbp.pl/api/exchangerates/rates/a/";
        String url = nbpApiUrl + normalizedCurrency + "/" + startDate + "/" + endDate + "/?format=json";
        NbpResponse nbpResponse = restTemplate.getForObject(url, NbpResponse.class);

        if (nbpResponse == null || nbpResponse.getRates() == null || nbpResponse.getRates().isEmpty()) {
            throw new IllegalArgumentException("NBP response does not contain exchange rates");
        }

        BigDecimal averageRate = calculateAverageRate(nbpResponse.getRates());
        NbpExchangeRateQuery query = new NbpExchangeRateQuery(
                normalizedCurrency,
                startDate,
                endDate,
                averageRate,
                LocalDateTime.now()
        );

        return nbpExchangeRateQueryRepository.save(query);
    }

    private BigDecimal calculateAverageRate(List<NbpRate> rates) {
        BigDecimal sum = BigDecimal.ZERO;
        for (NbpRate rate : rates) {
            sum = sum.add(rate.getMid());
        }
        return sum.divide(BigDecimal.valueOf(rates.size()), 6, RoundingMode.HALF_UP);
    }

    public static class NbpResponse {
        private List<NbpRate> rates;

        public List<NbpRate> getRates() {
            return rates;
        }
    }

    public static class NbpRate {
        private BigDecimal mid;

        public BigDecimal getMid() {
            return mid;
        }
    }
}
