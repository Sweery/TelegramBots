package org.example.bot;

import org.example.core.CommandProcessor;
import org.example.service.CurrencyService;
import org.example.service.FinanceService;
import org.example.service.CurrencyService;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Класс Telegram-бота, отвечающий за взаимодействие с API Telegram.
 */

public class TelegramBot extends TelegramLongPollingBot {

    private final CommandProcessor commandProcessor;

    public TelegramBot() {
        FinanceService financeService = new FinanceService("jdbc:sqlite:finance_bot.db");
        financeService.initialize();
        CurrencyService currencyService = new CurrencyService();

        this.commandProcessor = new CommandProcessor(financeService, currencyService);
    }

    @Override
    public String getBotUsername() {
        return ("f1rst_java_bot");
    }

    @Override
    public String getBotToken() {
        return ("8299465257:AAEbGStiSGhC8koRi8hwgDRfB7fnnhtTFhM");
    }

    /**
     * Обрабатывает входящие сообщения от пользователей.
     * @param update объект обновления, содержащий информацию о входящем сообщении
     */
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String message = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getUserName();

            System.out.println("Входящее сообщение от chatId=" + chatId + "user="
                    + userName + ":" + message);

            String answer = commandProcessor.process(chatId, message);

            SendMessage sendMessage = new SendMessage();
            sendMessage.setChatId(String.valueOf(chatId));
            sendMessage.setText(answer);

            try {
                execute(sendMessage);
                System.out.println("Ответ отправлен chatId=" + chatId);
            } catch (TelegramApiException e) {
                System.out.println("Не удалось отправить сообщение chatId=" + chatId +
                        ":" + e.getMessage());
            }
        }
    }
}
