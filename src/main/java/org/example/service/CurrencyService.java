package org.example.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Сервис для получения курсов валют Центрального банка РФ.
 * Извлекает курсы USD, EUR и CNY.
 */
public class CurrencyService {

    private final Rates rates;
    private final DateTimeFormatter dateFormatter;

    /**
     * Создаёт сервис с реальным источником курсов ЦБ РФ.
     */
    public CurrencyService() {
        this(new CbRF());
    }

    /**
     * Создаёт сервис с URL API ЦБ РФ и форматом даты «dd.MM.yyyy».
     */
    public CurrencyService(Rates rates) {
        this.rates = rates;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    }

    /**
     * Возвращает актуальные курсы валют к RUB (RUB всегда = 1.0).
     * @return карта «код валюты → курс к RUB» (RUB всегда = 1.0)
     */
    public Map<String, Double> getRates() {
        return rates.getRates();
    }

    /**
     * Проверяет, поддерживается ли валюта с указанным кодом.
     *
     * @param code код валюты
     * @return true, если валюта есть в актуальных курсах
     */
    public boolean isCurrencySupported(String code) {
        return getRates().containsKey(code.toUpperCase());
    }

    /**
     * Конвертирует сумму из одной валюты в другую по актуальным курсам.
     *
     * @throws IllegalArgumentException если валюта не поддерживается
     */
    public double convert(double amount, String from, String to) {
        Map<String, Double> rates = getRates();
        String f = from.toUpperCase();
        String t = to.toUpperCase();
        if (!rates.containsKey(f))
            throw new IllegalArgumentException("Валюта не определена: " + from);
        if (!rates.containsKey(t))
            throw new IllegalArgumentException("Валюта не определена: " + to);
        return (amount * rates.get(f)) / rates.get(t);
    }

    /**
     * Конвертирует в базовую валюту (RUB).
     * Если валюта не найдена — возвращает исходную сумму (защита от падения).
     */
    public double convertToRub(double amount, String from) {
        Map<String, Double> rates = getRates();
        Double rate = rates.get(from.toUpperCase());
        return rate == null ? amount : amount * rate;
    }

    /**
     * Курс пары из from в to.
     */
    public double getRate(String from, String to) {
        return convert(1.0, from, to);
    }

    /**
     * Читаемое сообщение с курсами для Telegram.
     */
    public String getRatesMessage() {
        Map<String, Double> rates = getRates();
        if (rates.size() == 1) {
            return "Ошибка при получении курсов валют. Попробуйте позже.";
        }
        Map<String, String> names = new LinkedHashMap<>();
        names.put("USD", "Доллар США");
        names.put("EUR", "Евро");
        names.put("CNY", "Китайский юань");
        StringBuilder message = new StringBuilder();
        message.append("Курсы ЦБ РФ на ")
                .append(LocalDate.now().format(dateFormatter))
                .append(":\n");
        for (Map.Entry<String, String> entry : names.entrySet()) {
            Double rate = rates.get(entry.getKey());
            if (rate != null) {
                message.append(String.format(Locale.US, "%s (%s): %.2f руб.\n",
                        entry.getValue(), entry.getKey(), rate));
            }
        }
        return message.toString();
    }
}
