/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_TOKEN;
import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_USERNAME;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotToken;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotUsername;

/**
 * The bot deletes all messages posted to the TG group.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class DeleteBot extends TelegramLongPollingBot {

    @Getter
    private final String botUsername;

    public DeleteBot(
            @Value(TELEGRAM_BOT_TOKEN) String botToken,
            @Value(TELEGRAM_BOT_USERNAME) String botUsername
    ) {
        super(validateBotToken(botToken));
        this.botUsername = validateBotUsername(botUsername);
        log.info("DeleteBot initialized successfully with username: {}", this.botUsername);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            sendDeleteMessage(update.getMessage());
        }
    }

    private void sendDeleteMessage(Message message) {
        String chatId = message.getChatId().toString();
        Integer messageId = message.getMessageId();
        String text = message.getText();

        try {
            Thread.sleep(3000); // wait 3 seconds
            sendDeleteMessage(chatId, messageId, text);
        } catch (TelegramApiException | InterruptedException e) {
            log.error("Telegram bot {} failed execute message deletion {} ", botUsername, text, e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void sendDeleteMessage(String chatId, Integer messageId, String text) throws TelegramApiException {
        DeleteMessage deleteMessage = new DeleteMessage();
        deleteMessage.setChatId(chatId);
        deleteMessage.setMessageId(messageId);
        execute(deleteMessage);
        log.info("Message {} deleted successfully.", text);
    }
}
