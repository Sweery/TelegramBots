package org.example;

import org.example.service.CurrencyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для CurrencyService.
 */
class CurrencyServiceTest {

    private CurrencyService service;

    /**
     * Создаёт новый экземпляр CurrencyService перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        service = new CurrencyService();
    }

    /**
     * Проверяет, что getRatesMessage() никогда не возвращает null.
     */
    @Test
    void getRatesMessage_neverReturnsNull() {
        String result = service.getRatesMessage();
        assertNotNull(result, "Метод не должен возвращать null");
    }

    /**
     * Проверяет, что getRatesMessage() никогда не возвращает пустую строку.
     */
    @Test
    void getRatesMessage_neverReturnsEmpty() {
        String result = service.getRatesMessage();
        assertFalse(result.isEmpty(), "Метод не должен возвращать пустую строку");
    }

    /**
     * Проверяет, что при успешном запросе сообщение начинается с заголовка
     */
    @Test
    void getRatesMessage_startsWithHeader() {
        String result = service.getRatesMessage();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        assertTrue(result.startsWith("Курсы ЦБ РФ на " + today + ":"), "Ожидался заголовок с текущей датой, получено:\n" + result);
    }

    /**
     * Проверяет, что при успешном запросе сообщение содержит коды и названия нужных валют: USD, EUR, CNY.
     */
    @Test
    void getRatesMessage_containsTargetCurrencies() {
        String result = service.getRatesMessage();

        assertTrue(result.contains("USD"), "Должен быть USD");
        assertTrue(result.contains("EUR"), "Должен быть EUR");
        assertTrue(result.contains("CNY"), "Должен быть CNY");
        assertTrue(result.contains("Доллар США"), "Должно быть название USD");
        assertTrue(result.contains("Евро"), "Должно быть название EUR");
        assertTrue(result.contains("Китайский юань"), "Должно быть название CNY");
    }

    /**
     * Проверяет, что при успешном запросе сообщение содержит суффикс «руб.».
     */
    @Test
    void getRatesMessage_containsRubSuffix() {
        String result = service.getRatesMessage();

        assertTrue(result.contains("руб."), "Курсы должны быть в рублях");
    }
}