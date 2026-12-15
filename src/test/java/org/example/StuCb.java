package org.example;

import org.example.service.Rates;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Тестовый источник курсов — фиксированные значения, без сети.
 * Используется в тестах, чтобы не зависеть от реального API ЦБ.
 */
public class StuCb implements Rates {

    private final Map<String, Double> rates;

    public StuCb() {
        Map<String, Double> r = new LinkedHashMap<>();
        r.put("RUB", 1.0);
        r.put("USD", 92.5);
        r.put("EUR", 100.1);
        r.put("CNY", 12.3);
        this.rates = r;
    }

    @Override
    public Map<String, Double> getRates() {
        return rates;
    }
}