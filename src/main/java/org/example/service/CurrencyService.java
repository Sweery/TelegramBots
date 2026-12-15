package org.example.service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Сервис для получения курсов валют Центрального банка РФ.
 * Извлекает курсы USD, EUR и CNY.
 */

public class CurrencyService {

    private final String apiUrl;
    private final DateTimeFormatter dateFormatter;

    /**
     * Создаёт сервис с URL API ЦБ РФ и форматом даты «dd.MM.yyyy».
     */
    public CurrencyService() {
        this.apiUrl = "http://www.cbr.ru/scripts/XML_daily.asp";
        this.dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    }
    /**
     * Собирает сообщение с курсами USD, EUR и CNY на сегодня.
     * Если сеть или парсер упали, возвращает строку с ошибкой, а не бросает исключение.
     */
    public String getRatesMessage() {
        StringBuilder message = new StringBuilder();
        message.append("Курсы ЦБ РФ на ").append(LocalDate.now().format(dateFormatter)).append(":\n");

        Map<String, String> targetCurrencies = new LinkedHashMap<>();
        targetCurrencies.put("USD", "Доллар США");
        targetCurrencies.put("EUR", "Евро");
        targetCurrencies.put("CNY", "Китайский юань");

        try {
            URL url = new URL(apiUrl);
            try (InputStream is = url.openStream()) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(is);
                doc.getDocumentElement().normalize();

                NodeList valuteList = doc.getElementsByTagName("Valute");
                boolean foundAny = false;

                for (int i = 0; i < valuteList.getLength(); i++) {
                    Node node = valuteList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element element = (Element) node;
                        String charCode = getTagValue("CharCode", element);

                        if (targetCurrencies.containsKey(charCode)) {
                            foundAny = true;
                            int nominal = Integer.parseInt(getTagValue("Nominal", element));
                            double value = Double.parseDouble(getTagValue("Value", element).replace(",", "."));
                            double ratePerUnit = value / nominal;

                            message.append(String.format("%s (%s): %.2f руб.\n",
                                    targetCurrencies.get(charCode), charCode, ratePerUnit));
                        }
                    }
                }

                if (!foundAny) {
                    return "Не удалось найти нужные валюты в ответе ЦБ РФ.";
                }

            }
        } catch (Exception e) {
            System.err.println("Ошибка получения курсов: " + e.getMessage());
            return "Ошибка при получении курсов валют. Попробуйте позже.";
        }

        return message.toString();
    }

    /**
     * Достаёт текст первого тега с таким именем внутри элемента.
     * Если тега нет — возвращает пустую строку.
     */
    private String getTagValue(String tagName, Element element) {
        NodeList nodeList = element.getElementsByTagName(tagName);
        if (nodeList != null && nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }
}
