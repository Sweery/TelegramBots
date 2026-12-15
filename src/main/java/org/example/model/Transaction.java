package org.example.model;


/**
 * Класс, представляющий финансовую запись. Содержит информацию о типе операции, сумме и названию.
 */
public class  Transaction {
    private long userId;
    private final TransactionType type;
    private double sum;
    private final String currency;
    private String name;

    public Transaction(TransactionType type, double sum, String currency, String name) {
        this.type = type;
        this.sum = sum;
        this.currency = currency;
        this.name = name;
    }

    public Transaction(long userId, TransactionType type, double sum, String currency, String name) {
        this.userId = userId;
        this.type = type;
        this.sum = sum;
        this.currency = currency;
        this.name = name;
    }

    /**
     * Возврат Id
     * @return идентификатор
     */
    public long getId() {
        return userId;
    }

    /**
     * Возврат типа
     * @return тип
     */
    public TransactionType getType() {
        return type;
    }

    /**
     * Возврат суммы
     * @return сумма
     */
    public double getSum() {
        return sum;
    }

    /**
     * Возврат валюты
     *
     * @return валюта
     */
    public String getCurrency() {
        return currency;
    }
    /**
     * Возврат названия
     * @return название
     */
    public String getName() {
        return name;
    }

    /**
     * Изменяет значение параметра суммы
     * @param sum сумма
     */
    public void setSum(double sum) {
        this.sum = sum;
    }

    /**
     * Изменяет значение параметра названия
     * @param name название
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Возвращает строковое представление транзакции для отладки.
     *
     * @return отформатированная строка с полями транзакции
     */
    @Override
    public String toString() {
        return "Transaction{" +
                "type=" + type +
                ", sum=" + sum +
                ", name='" + name + '\'' +
                '}';
    }
}
