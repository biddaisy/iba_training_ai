package eu.ibagroup.moderator.telegram;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BotUtils {

    static String validateBotToken(String botToken) {
        Objects.requireNonNull(botToken, "Bot token cannot be null");

        String trimmedToken = botToken.trim();

        if (trimmedToken.isEmpty()) {
            throw new IllegalArgumentException("Bot token cannot be empty");
        }

        if (!trimmedToken.matches("\\d+:[-\\w]+")) {
            throw new IllegalArgumentException(
                    "Bot token format is invalid. Expected format: '123456789:ABCdefGHIjklMNOPQRSTUVWxyz0123456789'. " +
                            "Actual token: '" + maskedToken(trimmedToken) + "'"
            );
        }

        log.debug("Bot token validation passed");
        return trimmedToken;
    }

    static String validateBotUsername(String botUsername) {
        Objects.requireNonNull(botUsername, "Bot username cannot be null");

        String trimmedUsername = botUsername.trim();

        if (trimmedUsername.isEmpty()) {
            throw new IllegalArgumentException("Bot username cannot be empty");
        }

        if (!trimmedUsername.toLowerCase().matches("\\w+bot")) {
            log.warn("Bot username '{}' doesn't follow common naming convention (should end with 'bot')", trimmedUsername);
        }

        return trimmedUsername;
    }

    private static String maskedToken(String token) {
        if (token.length() <= 8) {
            return "***";
        }
        return token.substring(0, 4) + "..." + token.substring(token.length() - 4);
    }

}
