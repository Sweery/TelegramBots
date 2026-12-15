package org.example;

import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.service.FinanceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.sql.SQLException;
import java.util.List;

/**
 * Тесты для {@link FinanceService} — сервиса учёта доходов и расходов Telegram-бота.
 */
class FinanceServiceTest {

    private FinanceService service;
    private final long TEST_USER_ID = 999L;

    @BeforeEach
    void setUp() {
        File dbFile = new File("test_finance.db");
        if (dbFile.exists()) {
            dbFile.delete();
        }
        service = new FinanceService("jdbc:sqlite:test_finance.db");
        service.initialize();
    }

    @AfterEach
    void tearDown() {
        File dbFile = new File("test_finance.db");
        if (dbFile.exists() && !dbFile.delete())
            System.err.println("Не удалось удалить временную БД: " + dbFile.getAbsolutePath());
    }

    @Test
    void testAddAndGetExpenses() throws SQLException {
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.EXPENSE, 150.50, "RUB", "Кофе"));
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.EXPENSE, 50.00, "EUR", "Продукты"));

        List<Transaction> expenses = service.getTransaction(TEST_USER_ID, TransactionType.EXPENSE);

        Assertions.assertEquals(2, expenses.size());
        Assertions.assertEquals(150.5, expenses.get(0).getSum(), 0.001);
        Assertions.assertEquals("RUB", expenses.get(0).getCurrency());
        Assertions.assertEquals("Кофе", expenses.get(0).getName());

        Assertions.assertEquals(50.0, expenses.get(1).getSum(), 0.001);
        Assertions.assertEquals("EUR", expenses.get(1).getCurrency());
        Assertions.assertEquals("Продукты", expenses.get(1).getName());
    }

    @Test
    void testAddAndGetIncomes() throws SQLException {
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.INCOME, 10000.0, "RUB", "Зарплата"));
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.INCOME, 1000.0, "USD", "Фриланс"));

        List<Transaction> incomes = service.getTransaction(TEST_USER_ID, TransactionType.INCOME);

        Assertions.assertEquals(2, incomes.size());
        Assertions.assertEquals(10000.0, incomes.get(0).getSum(), 0.001);
        Assertions.assertEquals("RUB", incomes.get(0).getCurrency());
        Assertions.assertEquals("Зарплата", incomes.get(0).getName());

        Assertions.assertEquals(1000.0, incomes.get(1).getSum(), 0.001);
        Assertions.assertEquals("USD", incomes.get(1).getCurrency());
        Assertions.assertEquals("Фриланс", incomes.get(1).getName());
    }

    @Test
    void testEmptyList() throws SQLException {
        List<Transaction> expenses = service.getTransaction(TEST_USER_ID, TransactionType.EXPENSE);
        Assertions.assertEquals(0, expenses.size());
    }

    @Test
    void testDeleteExpense() throws SQLException {
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.EXPENSE, 100.0, "RUB", "Такси"));
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.EXPENSE, 200.0, "RUB", "Обед"));

        boolean deleted = service.deleteTransaction(TEST_USER_ID, TransactionType.EXPENSE, 1);
        Assertions.assertTrue(deleted);

        List<Transaction> expenses = service.getTransaction(TEST_USER_ID, TransactionType.EXPENSE);
        Assertions.assertEquals(1, expenses.size());
        Assertions.assertEquals(200.0, expenses.get(0).getSum(), 0.001);
        Assertions.assertEquals("Обед", expenses.get(0).getName());

        boolean deletedAgain = service.deleteTransaction(TEST_USER_ID, TransactionType.EXPENSE, 5);
        Assertions.assertFalse(deletedAgain);
    }

    @Test
    void testEditIncome() throws SQLException {
        service.addTransaction(new Transaction(TEST_USER_ID, TransactionType.INCOME, 1000.0, "RUB", "Подработка"));

        boolean edited = service.editTransaction(TEST_USER_ID, TransactionType.INCOME, 1, 500.0, "USD", "Премия");
        Assertions.assertTrue(edited);

        List<Transaction> incomes = service.getTransaction(TEST_USER_ID, TransactionType.INCOME);
        Assertions.assertEquals(500.0, incomes.get(0).getSum(), 0.001);
        Assertions.assertEquals("USD", incomes.get(0).getCurrency());
        Assertions.assertEquals("Премия", incomes.get(0).getName());
    }

    @Test
    void testEditNonExistentRecord() throws SQLException {
        boolean edited = service.editTransaction(TEST_USER_ID, TransactionType.EXPENSE, 1, 100.0, "RUB", "Неважно");
        Assertions.assertFalse(edited);
    }

    @Test
    void testDataIsolationBetweenUsers() throws SQLException {
        long user1 = 1L;
        long user2 = 2L;

        service.addTransaction(new Transaction(user1, TransactionType.EXPENSE, 100.0, "RUB", "Трата первого"));
        service.addTransaction(new Transaction(user2, TransactionType.EXPENSE, 200.0, "USD", "Трата второго"));

        List<Transaction> user1Expenses = service.getTransaction(user1, TransactionType.EXPENSE);
        List<Transaction> user2Expenses = service.getTransaction(user2, TransactionType.EXPENSE);

        Assertions.assertEquals(1, user1Expenses.size());
        Assertions.assertEquals(100.0, user1Expenses.get(0).getSum(), 0.001);
        Assertions.assertEquals("RUB", user1Expenses.get(0).getCurrency());

        Assertions.assertEquals(1, user2Expenses.size());
        Assertions.assertEquals(200.0, user2Expenses.get(0).getSum(), 0.001);
        Assertions.assertEquals("USD", user2Expenses.get(0).getCurrency());
    }
}
