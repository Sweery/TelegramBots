package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class CurrencyService {
    private final Map<String, Double> rates = new LinkedHashMap<>();

    public CurrencyService() {
        rates.put("RUB", 1.0);
        rates.put("USD", 92.50);
        rates.put("EUR", 100.10);
        rates.put("CNY", 12.30);
    }

    public boolean isSupported(String currency) {
        return rates.containsKey(currency.toUpperCase());
    }

    public double convert(double amount, String from, String to) {
        double fromRate = rates.get(from.toUpperCase());
        double toRate = rates.get(to.toUpperCase());
        return (amount * fromRate) / toRate;
    }

    public Map<String, Double> getRates() {
        return rates;
    }
}
