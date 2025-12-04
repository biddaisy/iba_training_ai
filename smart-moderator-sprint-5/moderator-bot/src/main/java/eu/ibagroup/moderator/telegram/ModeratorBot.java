/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;

import static eu.ibagroup.moderator.telegram.BotUtils.validateBotToken;
import static eu.ibagroup.moderator.telegram.BotUtils.validateBotUsername;

/**
 * Telegram Bot implementation for message moderation.
 * Handles incoming updates from Telegram servers and delegates processing
 * to the bot handler. Manages bot credentials and lifecycle.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
public class ModeratorBot extends TelegramLongPollingBot {

    private final String botUsername;
    private final ModeratorBotHandler botHandler;

    public ModeratorBot(
            @Value("${telegram.bot.username}") String botUsername,
            @Value("${telegram.bot.token}") String botToken,
            ModeratorBotHandler botHandler
    ) {
        super(validateBotToken(botToken));

        this.botUsername = validateBotUsername(botUsername);

        log.info(
                "ModeratorBot initialized successfully with username: {}",
                this.botUsername
        );

        this.botHandler = botHandler;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    /**
     * Main entry point for incoming Telegram updates.
     * Delegates all processing to the bot handler component.
     *
     * @param update the incoming Telegram update
     */
    @Override
    public void onUpdateReceived(Update update) {
        botHandler.handleIncomingMessage(update);
    }
}