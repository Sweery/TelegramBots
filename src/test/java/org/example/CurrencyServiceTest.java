package org.example;

import org.example.service.CurrencyService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

/**
 * Проверяют получение курсов, проверку поддерживаемости валюты, конвертацию и формирование сообщения с курсами.
 * Изолированы от сети за счёт использования StuCb.
 */
class CurrencyServiceTest {

    private CurrencyService service;

    /**
     * Создаёт сервис с фиксированными курсами.
     */
    @BeforeEach
    void setUp() {
        service = new CurrencyService(new StuCb());
    }

    /**
     * Проверяет, что getRates() возвращает все валюты заглушки.
     */
    @Test
    void ratesContainsAllCurrencies() {
        Map<String, Double> rates = service.getRates();
        Assertions.assertEquals(1.0, rates.get("RUB"), 0.0001);
        Assertions.assertEquals(92.5, rates.get("USD"), 0.0001);
        Assertions.assertEquals(100.1, rates.get("EUR"), 0.0001);
        Assertions.assertEquals(12.3, rates.get("CNY"), 0.0001);
    }

    /**
     * Проверяет isCurrencySupported() для известных и неизвестной валют.
     */
    @Test
    void hasCurrencySupported() {
        Assertions.assertTrue(service.isCurrencySupported("USD"));
        Assertions.assertTrue(service.isCurrencySupported("rub"));
        Assertions.assertFalse(service.isCurrencySupported("TBD"));
    }

    /**
     * Проверяет конвертацию USD → RUB.
     */
    @Test
    void convertUsdToRub() {
        Assertions.assertEquals(925.0, service.convert(10, "USD", "RUB"), 0.001);
    }

    /**
     * Проверяет конвертацию RUB → USD.
     */
    @Test
    void convertRubToUsd() {
        Assertions.assertEquals(0.5, service.convert(46.25, "RUB", "USD"), 0.001);
    }

    /**
     * Проверяет конвертацию USD → EUR.
     */
    @Test
    void convertUsdToEur() {
        Assertions.assertEquals(92.4076, service.convert(100, "USD", "EUR"), 0.01);
    }

    /**
     * Проверяет перевод в RUB для EUR и RUB.
     */
    @Test
    void toRubWorks() {
        Assertions.assertEquals(500.5, service.convertToRub(5, "EUR"), 0.001);
        Assertions.assertEquals(300.0, service.convertToRub(300, "RUB"), 0.001);
    }

    /**
     * Проверяет, что неизвестная валюта в convertToRub() возвращает исходную сумму.
     */
    @Test
    void toRubUnknownCurrency() {
        Assertions.assertEquals(123.0, service.convertToRub(123, "TBD"), 0.001);
    }

    /**
     * Проверяет курс пары USD → RUB.
     */
    @Test
    void rateUsdToRub() {
        Assertions.assertEquals(92.5, service.getRate("USD", "RUB"), 0.001);
    }

    /**
     * Проверяет, что сообщение с курсами содержит нужные валюты.
     */
    @Test
    void ratesMessageContainsCurrencies() {
        String result = service.getRatesMessage();
        Assertions.assertTrue(result.contains("USD"));
        Assertions.assertTrue(result.contains("EUR"));
        Assertions.assertTrue(result.contains("CNY"));
        Assertions.assertTrue(result.contains("руб."));
    }
}