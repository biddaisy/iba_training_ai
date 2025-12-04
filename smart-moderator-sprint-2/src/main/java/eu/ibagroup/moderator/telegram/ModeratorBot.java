/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import eu.ibagroup.moderator.StopWordService;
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
import java.util.Set;
import java.util.stream.Collectors;

import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_TOKEN;
import static eu.ibagroup.moderator.AppProps.TELEGRAM_BOT_USERNAME;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotToken;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotUsername;

/**
 * The bot deletes messages posted to the TG group if the message text contains any stop word.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class ModeratorBot extends TelegramLongPollingBot {

    private final StopWordService stopWordService;

    @Getter
    private final String botUsername;

    public ModeratorBot(
            @Value(TELEGRAM_BOT_TOKEN) String botToken,
            @Value(TELEGRAM_BOT_USERNAME) String botUsername,
            StopWordService stopWordService
    ) {
        super(validateBotToken(botToken));
        this.botUsername = validateBotUsername(botUsername);
        this.stopWordService = stopWordService;

        log.info(
                "ModeratorBot initialized successfully with username: {}",
                this.botUsername
        );

    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {
            Message message = update.getMessage();

            Long chatId = message.getChatId();
            String text = message.getText();
            Integer messageId = message.getMessageId();

            Set<String> wordsInMessage = getWordsInMessage(text);

            boolean hasStopWord = stopWordService.hasStopWord(chatId, wordsInMessage);

            if (hasStopWord) {
                try {
                    Thread.sleep(3000); // wait 3 seconds
                    deleteMessage(chatId, messageId);

                    log.info("Message was successfully deleted.");

                    String userName = update.getMessage().getFrom().getUserName();

                    reply(chatId, userName);

                } catch (TelegramApiException e) {
                    log.error("Telegram bot {} failed execute message '{}' deletion ", botUsername, text, e);
                } catch (InterruptedException e) {
                    log.error("Telegram bot {} interrupted processing message '{}' deletion", botUsername, text, e);
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void reply(Long chatId, String userName) throws TelegramApiException {
        SendMessage reply = new SendMessage(
                chatId.toString(),
                "Message from user '%s' was deleted successfully."
                        .formatted(userName)
        );

        execute(reply);
    }

    private void deleteMessage(Long chatId, Integer messageId) throws TelegramApiException {
        DeleteMessage deleteMessage = new DeleteMessage();
        deleteMessage.setChatId(chatId);
        deleteMessage.setMessageId(messageId);

        execute(deleteMessage);
    }

    private static Set<String> getWordsInMessage(String text) {
        return Arrays.stream(text.toLowerCase().split("\\W+")) // separator any non-word character(s)
                .filter(w -> !w.isBlank())
                .collect(Collectors.toSet());
    }
}