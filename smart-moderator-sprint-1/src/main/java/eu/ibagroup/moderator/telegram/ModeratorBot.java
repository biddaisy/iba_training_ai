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
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Arrays;
import java.util.List;

import static eu.ibagroup.moderator.AppProps.*;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotToken;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotUsername;

/**
 * The bot analyzes messages for stop-words and deletes inappropriate content.
 *
 * @author Mikhail Ramanovich (mramanovich@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class ModeratorBot extends TelegramLongPollingBot {

    @Getter
    private final String botUsername;

    private final List<String> stopWords;

    public ModeratorBot(
            @Value(TELEGRAM_BOT_TOKEN) String botToken,
            @Value(TELEGRAM_BOT_USERNAME) String botUsername,
            @Value(MODERATOR_STOP_WORDS_SPAM_BADWORD_INAPPROPRIATE) String stopWordsConfig
    ) {
        super(validateBotToken(botToken));
        this.botUsername = validateBotUsername(botUsername);
        this.stopWords = parseStopWords(stopWordsConfig);

        log.info(
                "ModeratorBot initialized successfully with username: {} and {} stop words",
                this.botUsername,
                this.stopWords.size()
        );
        log.debug("Stop words: {}", this.stopWords);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            processMessage(update.getMessage());
        }
    }

    private void processMessage(Message message) {
        String text = message.getText();
        String userName = getUserName(message);
        String chatId = message.getChatId().toString();
        Integer messageId = message.getMessageId();

        if (containsStopWord(text)) {
            log.info("Stop-word detected in message from user '{}': {}", userName, text);
            deleteMessageWithNotification(chatId, messageId, userName, text);
        }
    }

    private boolean containsStopWord(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        String lowerCaseText = text.toLowerCase();

        return stopWords.stream()
                .anyMatch(lowerCaseText::contains);
    }

    private void deleteMessageWithNotification(String chatId, Integer messageId, String userName, String originalText) {
        try {
             // Delete the offensive message
            deleteMessage(chatId, messageId);
            log.info("Message with stop-word from user '{}' deleted successfully.", userName);

            // Send notification
            sendNotification(chatId, userName);

        } catch (TelegramApiException e) {
            log.error("Failed to process message deletion for user '{}' with text: {}", userName, originalText, e);
        }
    }

    private void deleteMessage(String chatId, Integer messageId) throws TelegramApiException {
        DeleteMessage deleteMessage = new DeleteMessage();
        deleteMessage.setChatId(chatId);
        deleteMessage.setMessageId(messageId);
        execute(deleteMessage);
    }

    private void sendNotification(String chatId, String userName) throws TelegramApiException {
        String notificationText = String.format("Message from user '%s' was deleted successfully.", userName);

        SendMessage notification = new SendMessage();
        notification.setChatId(chatId);
        notification.setText(notificationText);

        execute(notification);
        log.debug("Notification sent for deleted message from user '{}'", userName);
    }

    private String getUserName(Message message) {
        if (message.getFrom() != null) {
            String firstName = message.getFrom().getFirstName();
            String lastName = message.getFrom().getLastName();

            if (lastName != null && !lastName.isEmpty()) {
                return firstName + " " + lastName;
            }
            return firstName;
        }
        return "Unknown User";
    }

    private List<String> parseStopWords(String stopWordsConfig) {
        return Arrays.stream(stopWordsConfig.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(word -> !word.isEmpty())
                .toList();
    }
}