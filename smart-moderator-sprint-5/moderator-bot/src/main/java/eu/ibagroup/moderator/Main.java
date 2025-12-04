/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator;

import eu.ibagroup.moderator.telegram.ModeratorBot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * Main bot application class.
 * Starts Spring Boot application, and registers the Telegram bot.
 * Manages application lifecycle and bot registration with Telegram servers.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
@SpringBootApplication
@EnableMongoAuditing
@Slf4j
@PropertySource(value = {"application-common.properties", "application.properties"})
@RequiredArgsConstructor
public class Main {

    private final ModeratorBot telegramBot;

    static void main(String[] args) {
        new SpringApplicationBuilder(Main.class).run(args);
    }

    /**
     * Once Spring Boot application fully started, perform the bot registration
     */
    @EventListener(ApplicationReadyEvent.class)
    public void init() throws TelegramApiException {

        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);

        try {
            telegramBotsApi.registerBot(telegramBot);
            log.info("Moderator Bot is successfully registered with the Telegram server");
        } catch (TelegramApiRequestException e) {
            log.error("Error while registering Telegram bot", e);
            System.exit(1);
        }
    }
}