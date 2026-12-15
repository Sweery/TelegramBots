package org.example.service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Получает курсы USD, EUR, CNY с сайта ЦБ РФ.
 * При любой ошибке сети/парсинга возвращает только с RUB.
 */
public class CbRF implements Rates {
    private final String apiUrl;

    /**
     * Создаёт провайдер с адресом XML-фида ЦБ РФ.
     */
    public CbRF() {
        this.apiUrl = "http://www.cbr.ru/scripts/XML_daily.asp";
    }

    /**
     * Загружает XML ЦБ РФ и возвращает курсы целевых валют к RUB.
     *
     * @return карта "код валюты → курс к RUB"
     */
    @Override
    public Map<String, Double> getRates() {
        Map<String, Double> rates = new LinkedHashMap<>();
        rates.put("RUB", 1.0);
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
                for (int i = 0; i < valuteList.getLength(); i++) {
                    Node node = valuteList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element element = (Element) node;
                        String charCode = getTagValue("CharCode", element);
                        if (targetCurrencies.containsKey(charCode)) {
                            int nominal = Integer.parseInt(getTagValue("Nominal", element));
                            double value = Double.parseDouble(
                                    getTagValue("Value", element).replace(",", "."));
                            rates.put(charCode, value / nominal);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка получения курсов: " + e.getMessage());
        }
        return rates;
    }

    /**
     * Возвращает текст первого тега с указанным именем внутри элемента.
     *
     * @param tagName имя тега
     * @param element родительский элемент
     * @return текст тега или пустая строка, если тег не найден
     */
    private String getTagValue(String tagName, Element element) {
        NodeList nodeList = element.getElementsByTagName(tagName);
        if (nodeList != null && nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }
}
