package org.example.core;

import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.service.CurrencyService;
import org.example.service.FinanceService;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс, содержащий основную логику обработки команд Telegram-бота.
 */
public class CommandProcessor {
    private final FinanceService financeService;
    private final CurrencyService currencyService;
    private final String BASE_CURRENCY = "RUB";


    public CommandProcessor(FinanceService financeService, CurrencyService currencyService) {
        this.financeService = financeService;
        this.currencyService = currencyService;
    }

    /**
     * Главный метод обработки входящего сообщения.
     * Разбивает входящий текст на команду и аргументы, определяет тип команды
     * и вызывает соответствующий вспомогательный метод.
     * @param userId идентификатор пользователя в Telegram
     * @param text   полный текст сообщения от пользователя
     * @return строка с ответом для пользователя
     */
    public String process(long userId, String text) {
        String[] parts = text.trim().split("\\s+");
        String command = parts[0];
        try {
            switch (command) {
                case "/start":
                    return "Привет! Я финансовый бот. " +
                            "С моей помощью ты можешь записывать свои траты и доходы, " +
                            "а также получать сводку по бюджету.";
                case "/help":
                    return "Справка по командам:\n" +
                            "/add_expense <сумма> <код валюты> <название> — добавить трату\n" +
                            "/add_income <сумма> <код валюты> <название> — добавить доход\n" +
                            "/list_expenses — список трат\n" +
                            "/list_incomes — список доходов\n" +
                            "/sum_expenses — сумма трат\n" +
                            "/sum_incomes — сумма доходов\n" +
                            "/delete_expense <номер> — удалить трату\n" +
                            "/delete_income <номер> — удалить доход\n" +
                            "/edit_expense <номер> <новая сумма> <код валюты> <новое название> — изменить трату\n" +
                            "/edit_income <номер> <новая сумма> <код валюты> <новое название> — изменить доход\n" +
                            "/convert <сумма> <из валюты> <в валюту> — конвертер валют\n" +
                            "/rates — курсы валют\n" +
                            "/balance — общий баланс";
                case "/add_expense":
                    return addTransaction(userId, parts, TransactionType.EXPENSE,
                            "Трата успешно добавлена!");
                case "/add_income":
                    return addTransaction(userId, parts, TransactionType.INCOME,
                            "Доход успешно добавлен!");
                case "/list_expenses":
                    return listTransactions(userId, TransactionType.EXPENSE,
                            "Ваши траты: ");
                case "/list_incomes":
                    return listTransactions(userId, TransactionType.INCOME,
                            "Ваши доходы: ");
                case "/delete_expense":
                    return deleteTransaction(userId, parts, TransactionType.EXPENSE);
                case "/delete_income":
                    return deleteTransaction(userId, parts, TransactionType.INCOME);
                case "/edit_expense":
                    return editTransaction(userId, parts, TransactionType.EXPENSE);
                case "/edit_income":
                    return editTransaction(userId, parts, TransactionType.INCOME);
                case "/sum_expenses":
                    return getSum(userId, TransactionType.EXPENSE,
                            "Сумма ваших трат: ");
                case "/sum_incomes":
                    return getSum(userId, TransactionType.INCOME,
                            "Сумма ваших доходов: ");
                case "/convert":
                    return currencyService.getRatesMessage();
                case "/rates":
                    return currencyService.getRatesMessage();
                case "/balance":
                    return getBalance(userId);
                default:
                    return "Неизвестная команда. Введите /help для справки.";
            }
        } catch (Exception e) {
            return "Ошибка выполнения команды. Проверьте введенные данные." + e.getMessage();
        }
    }

    /**
     * Извлекает актуальные курсы валют по отношению к базовой валюте (RUB)
     * из текстового сообщения, возвращаемого сервисом валют.
     *
     * @return карта с кодами валют
     */
    private Map<String, Double> parseRatesFromApi() {
        Map<String, Double> rates = new HashMap<>();
        rates.put(BASE_CURRENCY, 1.0);

        String message = currencyService.getRatesMessage();
        Pattern pattern = Pattern.compile("\\(([A-Z]{3})\\):\\s*([0-9]+[.,][0-9]+)");
        Matcher matcher = pattern.matcher(message);
        while (matcher.find()) {
            String code = matcher.group(1);
            double rate = Double.parseDouble(matcher.group(2).replace(",", "."));
            rates.put(code, rate);
        }
        return rates;
    }

    /**
     * Конвертирует указанную сумму из одной валюты в другую на основе переданной карты курсов.
     *
     * @param amount сумма для конвертации
     * @param from   код исходной валюты
     * @param to     код целевой валюты
     * @param rates  карта актуальных курсов валют по отношению к базовой валюте
     * @return сконвертированная сумма в целевой валюте
     */
    private double convert(double amount, String from, String to, Map<String, Double> rates) {
        return (amount * rates.get(from)) / rates.get(to);
    }

    /**
     * Обрабатывает добавление новой транзакции
     * @param userId идентификатор пользователя
     * @param parts массив слов из сообщения пользователя
     * @param type тип транзакции (расход или доход)
     * @param s сообщение, которое будет возвращено при успешном добавлении
     * @return сообщение об успехе или текст ошибки
     */
    private String addTransaction(long userId, String[] parts, TransactionType type, String s) throws SQLException {
        if (parts.length < 4)
            return "Формат: " + (type == TransactionType.EXPENSE ? "/add_expense" : "/add_income") +
                    " <сумма> <название> ";
        double amount;
        try {
            amount = Double.parseDouble(parts[1]);
            if (amount <= 0)
                return "Ошибка. Сумма должна быть больше нуля.";
        } catch (NumberFormatException e) {
            return "Ошибка. Сумма должна быть числом.";
        }
        String currency = parts[2].toUpperCase();
        Map<String, Double> rates = parseRatesFromApi();
        if (!rates.containsKey(currency))
            return "Ошибка. Валюта не определена.";
        String name = String.join(" ", Arrays.copyOfRange(parts, 3, parts.length));
        Transaction transaction = new Transaction(userId, type, amount, currency, name);
        financeService.addTransaction(transaction);
        if (!currency.equals(BASE_CURRENCY)) {
            double inRub = convert(amount, currency, BASE_CURRENCY, rates);
            String inRubStr = String.format("%.2f", inRub).replace(',', '.');
            return s + " Эквивалент в RUB: " + inRubStr;
        }
        return s;
    }

    /**
     * Формирует нумерованный список транзакций заданного типа для вывода пользователю.
     * @param userId идентификатор пользователя
     * @param type   тип запрашиваемых транзакций (расход или доход)
     * @param title  заголовок списка
     * @return отформатированная строка со списком
     */
    private String listTransactions(long userId, TransactionType type, String title) {
        List<Transaction> list;
        try {
            list = financeService.getTransaction(userId, type);
        } catch (SQLException e) {
            return "Ошибка при получении данных из базы данных.";
        }
        if (list.isEmpty())
            return "Список пуст.";
        Map<String, Double> rates = parseRatesFromApi();
        StringBuilder str = new StringBuilder(title).append("\n");
        for (int i = 0; i < list.size(); i++) {
            Transaction t = list.get(i);
            double sum = t.getSum();
            String amountStr = (sum == (long) sum) ? String.valueOf((long) sum) : String.valueOf(sum);
            double inRub = convert(sum, t.getCurrency(), BASE_CURRENCY, rates);
            String inRubStr = String.format("%.2f", inRub).replace(',', '.');
            str.append(i + 1).append(") ")
                    .append(amountStr).append(" ").append(t.getCurrency())
                    .append(" — ").append(t.getName())
                    .append(" (").append(inRubStr).append(" RUB)\n");
        }
        return str.toString();
    }

    /**
     * Удаляет транзакцию по её уникальному идентификатору.
     * @param userId идентификатор пользователя
     * @param parts  массив слов из сообщения пользователя
     * @param type   тип транзакции (расход или доход)
     * @return сообщение об успешном удалении или текст ошибки
     */
    private String deleteTransaction(long userId, String[] parts, TransactionType type) {
        if (parts.length < 2)
            return "Формат: " + (type == TransactionType.EXPENSE ? "/delete_expense" : "/delete_income") +
                    " <номер> ";
        int id;
        try {
            id = Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return "Ошибка. ID должен быть числом.";
        }
        boolean deleted;
        try {
            deleted = financeService.deleteTransaction(userId, type, id);
        } catch (SQLException e) {
            return "Ошибка при получении данных из базы данных.";
        }
        if (!deleted)
            return "Ошибка. Записи с таким ID не существует.";
        return "Запись успешно удалена.";
    }

    /**
     * Редактирует существующую транзакцию по её идентификатору.
     * @param userId идентификатор пользователя
     * @param parts  массив слов из сообщения пользователя
     * @param type   тип транзакции (расход или доход)
     * @return сообщение об успешном изменении или текст ошибки
     */
    private String editTransaction(long userId, String[] parts, TransactionType type) {
        if (parts.length < 5)
            return "Формат: " + (type == TransactionType.EXPENSE ? "/edit_expense" : "/edit_income") +
                    " <номер> <новая сумма> <код валюты> <новое название>";
        int id;
        double newAmount;
        try {
            id = Integer.parseInt(parts[1]);
            newAmount = Double.parseDouble(parts[2]);
            if (newAmount <= 0)
                return "Ошибка: сумма должна быть больше нуля.";
        } catch (Exception e) {
            return "Ошибка: номер и сумма должны быть числами.";
        }
        String newCurrency = parts[3].toUpperCase();
        Map<String, Double> rates = parseRatesFromApi();
        if (!rates.containsKey(newCurrency))
            return "Ошибка: валюта не определена.";

        String newName = String.join(" ", Arrays.copyOfRange(parts, 4, parts.length));
        boolean updated;
        try {
            updated = financeService.editTransaction(userId, type, id, newAmount, newCurrency, newName);
        } catch (SQLException e) {
            return "Ошибка при редактировании записи в базе данных.";
        }
        if (!updated)
            return "Ошибка: записи с таким номером не существует.";
        return "Запись №" + id + " успешно изменена.";
    }

    /**
     * Вычисляет и форматирует статистику по транзакциям.
     * @param userId идентификатор пользователя
     * @param type   тип транзакций (расход или доход)
     * @param title  заголовок для вывода
     * @return отформатированная строка со статистикой
     */
    private String getSum(long userId, TransactionType type, String title) {
        List<Transaction> list;
        try {
            list = financeService.getTransaction(userId, type);
        } catch (SQLException e) {
            return "Ошибка при получении данных из базы данных.";
        }
        Map<String, Double> rates = parseRatesFromApi();
        double sum = 0.0;
        for (Transaction t : list) {
            sum += convert(t.getSum(), t.getCurrency(), BASE_CURRENCY, rates);
        }
        String sumStr = String.format("%.2f", sum).replace(',', '.');
        return title + sumStr + " " + BASE_CURRENCY;
    }

    /**
     * Конвертирует указанную сумму из одной валюты в другую по текущему курсу без сохранения операции в базу данных.
     *
     * @param parts массив слов из сообщения пользователя (команда, сумма, исходная валюта, целевая валюта)
     * @return отформатированная строка с результатом конвертации и курсом или текст ошибки
     */
    private String convertCurrency(String[] parts) {
        if (parts.length < 4)
            return "Формат: /convert <сумма> <из валюты> <в валюту>";
        double amount;
        try {
            amount = Double.parseDouble(parts[1]);
            if (amount <= 0)
                return "Сумма должна быть больше нуля";
        } catch (Exception e) {
            return "Сумма должна быть числом.";
        }
        String from = parts[2].toUpperCase();
        String to = parts[3].toUpperCase();
        Map<String, Double> rates = parseRatesFromApi();
        if (!rates.containsKey(from) || !rates.containsKey(to))
            return "Ошибка: валюта не определена.";
        double result = convert(amount, from, to, rates);
        double rate = convert(1.0, from, to, rates);
        StringBuilder str = new StringBuilder();
        str.append(amount).append(" ").append(from).append(" = ").append(result).append(" ")
                .append(to).append(" (курс ").append(rates).append(")");
        return str.toString();
    }

    /**
     * Вычисляет и возвращает общий баланс пользователя в базовой валюте (RUB), а также общие суммы доходов и трат.
     *
     * @param userId идентификатор пользователя
     * @return отформатированная строка с балансом, доходами и тратами или сообщение об ошибке
     */
    private String getBalance(long userId) {
        List<Transaction> incomes;
        List<Transaction> expenses;
        try {
            incomes = financeService.getTransaction(userId, TransactionType.INCOME);
            expenses = financeService.getTransaction(userId, TransactionType.EXPENSE);
        } catch (SQLException e) {
            return "Ошибка при получении данных из базы данных.";
        }
        double totalIncome = 0.0;
        double totalExpense = 0.0;
        Map<String, Double> rates = parseRatesFromApi();
        for (Transaction t : incomes) {
            totalIncome += convert(t.getSum(), t.getCurrency(), BASE_CURRENCY, rates);
        }
        for (Transaction t : expenses) {
            totalExpense += convert(t.getSum(), t.getCurrency(), BASE_CURRENCY, rates);
        }
        double balance = totalIncome - totalExpense;
        StringBuilder sb = new StringBuilder();
        sb.append("Общий баланс: ").append(balance).append(" RUB\n").append("Доходы: ")
                .append(totalIncome).append(" RUB\n").append("Траты: ")
                .append(totalExpense).append(" RUB");
        return sb.toString();
    }
}
