package org.example;

import org.example.core.CommandProcessor;
import org.example.service.CurrencyService;
import org.example.service.FinanceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Тесты для проверки корректности обработки команд бота.
 */
public class CommandProcessorTest {
    private CommandProcessor processor;
    private FinanceService service;
    private CurrencyService currencyService;

    /**
     * Создаёт временную БД, инициализирует сервисы и процессор перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        File dbFile = new File("test_command_processor.db");
        if (dbFile.exists()) {
            dbFile.delete();
        }
        service = new FinanceService("jdbc:sqlite:test_command_processor.db");
        service.initialize();
        currencyService = new CurrencyService(new StuCb());
        processor = new CommandProcessor(service, currencyService);
    }

    /**
     * Удаляет временную БД после каждого теста.
     */
    @AfterEach
    void tearDown() {
        File dbFile = new File("test_command_processor.db");
        if (dbFile.exists() && !dbFile.delete())
            System.err.println("Не удалось удалить временную БД: " + dbFile.getAbsolutePath());
    }

    /**
     * Проверяет вывод списка курсов валют к RUB.
     */
    @Test
    void testGetRates() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String today = LocalDate.now().format(formatter);
        String expected = "Курсы ЦБ РФ на " + today + ":\n"
                + "Доллар США (USD): 92.50 руб.\n"
                + "Евро (EUR): 100.10 руб.\n"
                + "Китайский юань (CNY): 12.30 руб.\n";
        Assertions.assertEquals(expected, processor.process(1L, "/rates"));
    }

    /**
     * Проверяет успешное добавление траты в RUB.
     */
    @Test
    void testAddExpenseRub() {
        String result = processor.process(1L, "/add_expense 300 RUB кофе");
        Assertions.assertEquals("Трата успешно добавлена!", result);
        String list = processor.process(1L, "/list_expenses");
        Assertions.assertEquals("Ваши траты: \n1) 300 RUB — кофе (300.00 RUB)\n", list);
    }

    /**
     * Проверяет успешное добавление траты в иностранной валюте.
     */
    @Test
    void testAddExpenseForeignCurrency() {
        String result = processor.process(1L, "/add_expense 50 EUR продукты");
        Assertions.assertEquals("Трата успешно добавлена! Эквивалент в RUB: 5005.00", result);
    }

    /**
     * Проверяет успешное добавление дохода в RUB.
     */
    @Test
    void testAddIncomeRub() {
        String result = processor.process(1L, "/add_income 100000 RUB зарплата");
        Assertions.assertEquals("Доход успешно добавлен!", result);
        String list = processor.process(1L, "/list_incomes");
        Assertions.assertEquals("Ваши доходы: \n1) 100000 RUB — зарплата (100000.00 RUB)\n", list);
    }

    /**
     * Проверяет успешное добавление дохода в иностранной валюте.
     */
    @Test
    void testAddIncomeForeignCurrency() {
        String result = processor.process(1L, "/add_income 1000 USD фриланс");
        Assertions.assertEquals("Доход успешно добавлен! Эквивалент в RUB: 92500.00", result);
    }

    /**
     * Проверяет обработку ошибки при указании неизвестной валюты.
     */
    @Test
    void testAddUnknownCurrency() {
        String result = processor.process(1L, "/add_expense 100 TBD такси");
        Assertions.assertEquals("Ошибка. Валюта не определена.", result);
    }

    /**
     * Проверяет обработку ошибки, если сумма траты не является числом.
     */
    @Test
    void testAddExpenseBadSum() {
        String result = processor.process(1L, "/add_expense кофе RUB 300");
        Assertions.assertEquals("Ошибка. Сумма должна быть числом.", result);
    }

    /**
     * Проверяет обработку ошибки, если сумма дохода не является числом.
     */
    @Test
    void testAddIncomeBadSum() {
        String result = processor.process(1L, "/add_income зарплата RUB зарплата");
        Assertions.assertEquals("Ошибка. Сумма должна быть числом.", result);
    }

    /**
     * Проверяет обработку ошибки, если сумма траты отрицательная.
     */
    @Test
    void testAddExpenseMinusSum() {
        String result = processor.process(1L, "/add_expense -50 RUB штраф");
        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result);
    }

    /**
     * Проверяет обработку ошибки, если сумма дохода отрицательная.
     */
    @Test
    void testAddIncomeMinusSum() {
        String result = processor.process(1L, "/add_income -12000 RUB кредит");
        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result);
    }

    /**
     * Проверяет, что при пустом списке трат выводится сообщение об отсутствии записей.
     */
    @Test
    void testExpenseListEmpty() {
        String result = processor.process(1L, "/list_expenses");
        Assertions.assertEquals("Список пуст.", result);
    }

    /**
     * Проверяет вывод непустого списка трат в разных валютах.
     */
    @Test
    void testExpenseListNotEmpty() {
        processor.process(1L, "/add_expense 300 RUB кофе");
        processor.process(1L, "/add_expense 50 EUR продукты на неделю");
        String result = processor.process(1L, "/list_expenses");
        Assertions.assertEquals(
                "Ваши траты: \n" +
                        "1) 300 RUB — кофе (300.00 RUB)\n" +
                        "2) 50 EUR — продукты на неделю (5005.00 RUB)\n",
                result
        );
    }

    /**
     * Проверяет, что при пустом списке доходов выводится сообщение об отсутствии записей.
     */
    @Test
    void testIncomeListEmpty() {
        String result = processor.process(1L, "/list_incomes");
        Assertions.assertEquals("Список пуст.", result);
    }

    /**
     * Проверяет вывод непустого списка доходов в разных валютах.
     */
    @Test
    void testIncomeListNotEmpty() {
        processor.process(1L, "/add_income 100000 RUB зарплата");
        processor.process(1L, "/add_income 1000 USD фриланс");
        String result = processor.process(1L, "/list_incomes");
        Assertions.assertEquals(
                "Ваши доходы: \n" +
                        "1) 100000 RUB — зарплата (100000.00 RUB)\n" +
                        "2) 1000 USD — фриланс (92500.00 RUB)\n",
                result
        );
    }

    /**
     * Проверяет обработку ошибки при удалении траты с несуществующим ID.
     */
    @Test
    void testExpenseDeleteBadId() {
        String result = processor.process(1L, "/delete_expense 999");
        Assertions.assertEquals("Ошибка. Записи с таким ID не существует.", result);
    }

    /**
     * Проверяет обработку ошибки при удалении дохода с несуществующим ID.
     */
    @Test
    void testIncomeDeleteBadId() {
        String result = processor.process(1L, "/delete_income 999");
        Assertions.assertEquals("Ошибка. Записи с таким ID не существует.", result);
    }

    /**
     * Проверяет успешное удаление траты с проверкой состояния.
     */
    @Test
    void testExpenseDeleteSuccess() {
        processor.process(1L, "/add_expense 300 RUB кофе");
        String result = processor.process(1L, "/delete_expense 1");
        Assertions.assertEquals("Запись успешно удалена.", result);

        String list = processor.process(1L, "/list_expenses");
        Assertions.assertEquals("Список пуст.", list);
    }

    /**
     * Проверяет успешное удаление дохода с проверкой состояния.
     */
    @Test
    void testIncomeDeleteSuccess() {
        processor.process(1L, "/add_income 45600 RUB дивиденды");
        String result = processor.process(1L, "/delete_income 1");
        Assertions.assertEquals("Запись успешно удалена.", result);

        String list = processor.process(1L, "/list_incomes");
        Assertions.assertEquals("Список пуст.", list);
    }

    /**
     * Проверяет обработку ошибки при удалении траты, если ID не является числом.
     */
    @Test
    void testExpenseDeleteNoNumberId() {
        String result = processor.process(1L, "/delete_expense abc");
        Assertions.assertEquals("Ошибка. ID должен быть числом.", result);
    }

    /**
     * Проверяет обработку ошибки при удалении дохода, если ID не является числом.
     */
    @Test
    void testIncomeDeleteNoNumberId() {
        String result = processor.process(1L, "/delete_income abc");
        Assertions.assertEquals("Ошибка. ID должен быть числом.", result);
    }

    /**
     * Проверяет обработку ошибки при редактировании траты с несуществующим номером.
     */
    @Test
    void testExpenseEditBadId() {
        String result = processor.process(1L, "/edit_expense 999 999 RUB qwerty");
        Assertions.assertEquals("Ошибка: записи с таким номером не существует.", result);
    }

    /**
     * Проверяет обработку ошибки при редактировании дохода с несуществующим номером.
     */
    @Test
    void testIncomeEditBadId() {
        String result = processor.process(1L, "/edit_income 999 999 RUB qwerty");
        Assertions.assertEquals("Ошибка: записи с таким номером не существует.", result);
    }

    /**
     * Проверяет успешное редактирование траты с проверкой состояния.
     */
    @Test
    void testExpenseEditSuccess() {
        processor.process(1L, "/add_expense 150 RUB чай");
        String result = processor.process(1L, "/edit_expense 1 60 EUR продукты в магазине");
        Assertions.assertEquals("Запись №1 успешно изменена.", result);

        String list = processor.process(1L, "/list_expenses");
        Assertions.assertEquals("Ваши траты: \n1) 60 EUR — продукты в магазине (6006.00 RUB)\n", list);
    }

    /**
     * Проверяет успешное редактирование дохода с проверкой состояния.
     */
    @Test
    void testIncomeEditSuccess() {
        processor.process(1L, "/add_income 100000 RUB зарплата");
        String result = processor.process(1L, "/edit_income 1 120000 RUB премия");
        Assertions.assertEquals("Запись №1 успешно изменена.", result);

        String list = processor.process(1L, "/list_incomes");
        Assertions.assertEquals("Ваши доходы: \n1) 120000 RUB — премия (120000.00 RUB)\n", list);
    }

    /**
     * Проверяет обработку ошибки при редактировании траты с отрицательной суммой.
     */
    @Test
    void testExpenseEditMinusSum() {
        String result = processor.process(1L, "/edit_expense 1 -999 RUB qwerty");
        Assertions.assertEquals("Ошибка: сумма должна быть больше нуля.", result);
    }

    /**
     * Проверяет обработку ошибки при редактировании дохода с отрицательной суммой.
     */
    @Test
    void testIncomeEditMinusSum() {
        String result = processor.process(1L, "/edit_income 1 -999 RUB qwerty");
        Assertions.assertEquals("Ошибка: сумма должна быть больше нуля.", result);
    }

    /**
     * Проверяет обработку ошибки при редактировании траты, если ID не является числом.
     */
    @Test
    void testExpenseEditNoNumberId() {
        String result = processor.process(1L, "/edit_expense abc 999 RUB qwerty");
        Assertions.assertEquals("Ошибка: номер и сумма должны быть числами.", result);
    }

    /**
     * Проверяет обработку ошибки при редактировании дохода, если ID не является числом.
     */
    @Test
    void testIncomeEditNoNumberId() {
        String result = processor.process(1L, "/edit_income abc 999 RUB qwerty");
        Assertions.assertEquals("Ошибка: номер и сумма должны быть числами.", result);
    }

    /**
     * Проверяет конвертацию валют.
     */
    @Test
    void testConvertCurrency() {
        String result = processor.process(1L, "/convert 100 USD RUB");
        Assertions.assertEquals("100.0 USD = 9250.00 RUB (курс 92.5000)", result);
    }

    /**
     * Проверяет подсчёт суммы трат и общего баланса.
     */
    @Test
    void testSumAndBalance() {
        processor.process(1L, "/add_expense 300 RUB кофе");
        processor.process(1L, "/add_income 1000 USD фриланс");
        processor.process(1L, "/add_expense 60 EUR продукты в магазине");
        String sumExpenses = processor.process(1L, "/sum_expenses");
        Assertions.assertEquals("Сумма ваших трат: 6306.00 RUB", sumExpenses);
        String balance = processor.process(1L, "/balance");
        Assertions.assertEquals("""
                Общий баланс: 86194.00 RUB
                Доходы: 92500.00 RUB
                Траты: 6306.00 RUB""", balance);
    }
}
