//package org.example;
//
//import org.example.core.CommandProcessor;
//import org.example.service.FinanceService;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.io.File;
//
///**
// * Тесты для проверки корректности обработки команд бота.
// */
//public class CommandProcessorTest {
//    private CommandProcessor processor;
//    private FinanceService service;
//
//    /**
//     * Подготовка тестового окружения перед каждым тестом.
//     */
//    @BeforeEach
//    void setUp() {
//        File dbFile = new File("test_command_processor.db");
//        if (dbFile.exists()) {
//            dbFile.delete();
//        }
//        service = new FinanceService("jdbc:sqlite:test_command_processor.db");
//        service.initialize();
//        processor = new CommandProcessor(service);
//    }
//
//    /**
//     * Очистка тестового окружения. Удаляет временный файл базы данных,
//     * чтобы предотвратить засорение репозитория.
//     */
//    @AfterEach
//    void tearDown() {
//        File dbFile = new File("test_command_processor.db");
//        if (dbFile.exists() && !dbFile.delete())
//            System.err.println("Не удалось удалить временную БД: " + dbFile.getAbsolutePath());
//    }
//
//    /**
//     * Проверяет успешное добавление траты.
//     */
//    @Test
//    void testAddExpense() {
//        String result = processor.process(1L, "/add_expense 300 кофе");
//        Assertions.assertEquals("Трата успешно добавлена!", result);
//        String list = processor.process(1L, "/list_expenses");
//        Assertions.assertTrue(list.contains("300.0 - кофе"),
//                "После добавления трата должна быть в списке, получено: " + list);
//    }
//
//    /**
//     * Проверяет успешное добавление дохода.
//     */
//    @Test
//    void testAddIncome() {
//        String result = processor.process(1L, "/add_income 100000 зарплата");
//        Assertions.assertEquals("Доход успешно добавлен!", result);
//        String list = processor.process(1L, "/list_incomes");
//        Assertions.assertTrue(list.contains("100000.0 - зарплата"),
//                "После добавления доход должен быть в списке, получено: " + list);
//    }
//
//    /**
//     * Проверяет обработку ошибки, если сумма не является числом.
//     */
//    @Test
//    void testAddExpenseBadSum() {
//        String result = processor.process(1L, "/add_expense кофе 300");
//        Assertions.assertEquals("Ошибка. Сумма должна быть числом.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки, если сумма не является числом.
//     */
//    @Test
//    void testAddIncomeBadSum() {
//        String result = processor.process(1L, "/add_income зарплата зарплата");
//        Assertions.assertEquals("Ошибка. Сумма должна быть числом.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки, если сумма отрицательная.
//     */
//    @Test
//    void testAddExpenseMinusSum() {
//        String result = processor.process(1L, "/add_expense -50 штраф");
//        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки, если сумма отрицательная.
//     */
//    @Test
//    void testAddIncomeMinusSum() {
//        String result = processor.process(1L, "/add_income -12000 кредит");
//        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result);
//    }
//
//    /**
//     * Проверяет, что при пустом списке выводится сообщение об отсутствии записей.
//     */
//    @Test
//    void testExpenseListEmpty() {
//        String result = processor.process(1L, "/list_expenses");
//        Assertions.assertEquals("Список пуст.", result);
//    }
//
//    /**
//     * Проверяет, что при непустом списке выводится список, в котором есть какие-то траты.
//     */
//    @Test
//    void testExpenseListNotEmpty() {
//        processor.process(1L, "/add_expense 300 кофе");
//        processor.process(1L, "/add_expense 5000 продукты на неделю");
//        String result = processor.process(1L, "/list_expenses");
//        Assertions.assertTrue(result.startsWith("Ваши траты:"));
//        Assertions.assertTrue(result.contains("300.0 - кофе"),
//                "В списке должна быть трата 'кофе', получено: " + result);
//        Assertions.assertTrue(result.contains("5000.0 - продукты на неделю"),
//                "В списке должна быть трата 'продукты на неделю', получено: " + result);
//    }
//
//    /**
//     * Проверяет, что при пустом списке выводится сообщение об отсутствии записей.
//     */
//    @Test
//    void testIncomeListEmpty() {
//        String result = processor.process(1L, "/list_incomes");
//        Assertions.assertEquals("Список пуст.", result);
//    }
//
//    /**
//     * Проверяет, что при непустом списке выводится список, в котором есть какие-то доходы.
//     */
//    @Test
//    void testIncomeListNotEmpty() {
//        processor.process(1L, "/add_income 100000 зарплата");
//        processor.process(1L, "/add_income 40000 фриланс");
//        String result = processor.process(1L, "/list_incomes");
//        Assertions.assertTrue(result.startsWith("Ваши доходы:"));
//        Assertions.assertTrue(result.contains("100000.0 - зарплата"),
//                "В списке должен быть доход 'зарплата', получено: " + result);
//        Assertions.assertTrue(result.contains("40000.0 - фриланс"),
//                "В списке должен быть доход 'фриланс', получено: " + result);
//    }
//
//    /**
//     * Проверяет обработку ошибки при удалении записи с несуществующим ID.
//     */
//    @Test
//    void testExpenseDeleteBadId() {
//        String result = processor.process(1L, "/delete_expense 999");
//        Assertions.assertEquals("Ошибка. Записи с таким ID не существует.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки при удалении записи с несуществующим ID.
//     */
//    @Test
//    void testIncomeDeleteBadId() {
//        String result = processor.process(1L, "/delete_income 999");
//        Assertions.assertEquals("Ошибка. Записи с таким ID не существует.", result);
//    }
//
//    /**
//     * Проверяет успешное удаление траты с проверкой состояния.
//     */
//    @Test
//    void testExpenseDeleteSuccess() {
//        processor.process(1L, "/add_expense 300 кофе");
//        String result = processor.process(1L, "/delete_expense 1");
//        Assertions.assertEquals("Запись успешно удалена.", result);
//
//        String list = processor.process(1L, "/list_expenses");
//        Assertions.assertEquals("Список пуст.", list,
//                "После удаления единственной записи список должен быть пуст, получено: " + list);
//    }
//
//    /**
//     * Проверяет успешное удаление дохода с проверкой состояния.
//     */
//    @Test
//    void testIncomeDeleteSuccess() {
//        processor.process(1L, "/add_income 45600 дивиденды");
//        String result = processor.process(1L, "/delete_income 1");
//        Assertions.assertEquals("Запись успешно удалена.", result);
//        String list = processor.process(1L, "/list_incomes");
//        Assertions.assertEquals("Список пуст.", list,
//                "После удаления единственной записи список должен быть пуст, получено: " + list);
//    }
//
//    /**
//     * Проверяет обработку ошибки при удалении записи траты, если ID не является числом.
//     */
//    @Test
//    void testExpenseDeleteNoNumberId() {
//        String result = processor.process(1L, "/delete_expense abc");
//        Assertions.assertEquals("Ошибка. ID должен быть числом.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки при удалении записи дохода, если ID не является числом.
//     */
//    @Test
//    void testIncomeDeleteNoNumberId() {
//        String result = processor.process(1L, "/delete_income abc");
//        Assertions.assertEquals("Ошибка. ID должен быть числом.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки при редактировании записи траты с несуществующим номером.
//     */
//    @Test
//    void testExpenseEditBadId() {
//        String result = processor.process(1L, "/edit_expense 999 999 qwerty");
//        Assertions.assertEquals("Ошибка. Записи с таким номером не существует.", result);
//    }
//
//
//    /**
//     * Проверяет обработку ошибки при редактировании записи дохода с несуществующим номером.
//     */
//    @Test
//    void testIncomeEditBadId() {
//        String result = processor.process(1L, "/edit_income 999 999 qwerty");
//        Assertions.assertEquals("Ошибка. Записи с таким номером не существует.", result);
//    }
//
//    /**
//     * Проверяет успешное редактирование траты с проверкой состояния.
//     */
//    @Test
//    void testExpenseEditSuccess() {
//        processor.process(1L, "/add_expense 150 чай");
//        String result = processor.process(1L, "/edit_expense 1 500 латте");
//        Assertions.assertEquals("Запись успешно отредактирована!", result);
//        String list = processor.process(1L, "/list_expenses");
//        Assertions.assertTrue(list.contains("500.0 - латте"),
//                "Новая сумма и название должны быть в списке, получено: " + list);
//        Assertions.assertFalse(list.contains("150.0 - чай"),
//                "Старая запись не должна остаться, получено: " + list);
//    }
//
//    /**
//     * Проверяет успешное редактирование дохода с проверкой состояния.
//     */
//    @Test
//    void testIncomeEditSuccess() {
//        processor.process(1L, "/add_income 100000 зарплата");
//        String result = processor.process(1L, "/edit_income 1 120000 премия");
//        Assertions.assertEquals("Запись успешно отредактирована!", result);
//        String list = processor.process(1L, "/list_incomes");
//        Assertions.assertTrue(list.contains("120000.0 - премия"),
//                "Новая сумма и название должны быть в списке, получено: " + list);
//        Assertions.assertFalse(list.contains("100000.0 - зарплата"),
//                "Старая запись не должна остаться, получено: " + list);
//    }
//
//    /**
//     * Проверяет обработку ошибки при редактировании записи траты с отрицательным ID.
//     */
//    @Test
//    void testExpenseEditMinusSum() {
//        String result1 = processor.process(1L, "/edit_expense 1 -999 qwerty");
//        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result1);
//    }
//
//    /**
//     * Проверяет обработку ошибки при редактировании записи дохода с отрицательным ID.
//     */
//    @Test
//    void testIncomeEditMinusSum() {
//        String result1 = processor.process(1L, "/edit_income 1 -999 qwerty");
//        Assertions.assertEquals("Ошибка. Сумма должна быть больше нуля.", result1);
//    }
//
//    /**
//     * Проверяет обработку ошибки при редактировании траты, если ID не является числом.
//     */
//    @Test
//    void testExpenseEditNoNumberId() {
//        String result = processor.process(1L, "/edit_expense abc 999 qwerty");
//        Assertions.assertEquals("Ошибка. ID и сумма должны быть числами.", result);
//    }
//
//    /**
//     * Проверяет обработку ошибки при редактировании дохода, если ID не является числом.
//     */
//    @Test
//    void testIncomeEditNoNumberId() {
//        String result = processor.process(1L, "/edit_income abc 999 qwerty");
//        Assertions.assertEquals("Ошибка. ID и сумма должны быть числами.", result);
//    }
//}
