package org.example.service;

import java.util.Map;

/**
 * Источник курсов валют к RUB. Абстракция позволяет подменять реальный API ЦБ в тестах.
 */
public interface Rates {
    /**
     * Возвращает карту курсов валют к RUB. Всегда содержит RUB = 1.0.
     */
    Map<String, Double> getRates();
}
