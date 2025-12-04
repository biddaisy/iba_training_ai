/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_TOKEN;
import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_USERNAME;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotToken;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotUsername;

/**
 * The bot echoes all messages posted to the TG group.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class EchoBot extends TelegramLongPollingBot {

    @Getter
    private final String botUsername;

    public EchoBot(
            @Value(TELEGRAM_BOT_TOKEN) String botToken,
            @Value(TELEGRAM_BOT_USERNAME) String botUsername
    ) {
        super(validateBotToken(botToken));
        this.botUsername = validateBotUsername(botUsername);
        log.info("EchoBot initialized successfully with username: {}", this.botUsername);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            sendEcho(update.getMessage());
        }
    }

    private void sendEcho(Message message) {
        Long chatId = message.getChatId();
        String text = message.getText();
        Integer messageId = message.getMessageId();
        User sender = message.getFrom();
        Long senderId = sender.getId();

        String response = """
                Chat ID: %d
                Message ID: %d
                Sender ID: %d
                """
                .formatted(chatId, messageId, senderId);

        SendMessage reply = new SendMessage(chatId.toString(), response);
        try {
            execute(reply);
        } catch (TelegramApiException e) {
            log.error("Telegram bot {} failed execute message {} ", botUsername, text, e);
        }
    }
}