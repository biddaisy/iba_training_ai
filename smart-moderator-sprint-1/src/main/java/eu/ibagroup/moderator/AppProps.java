package eu.ibagroup.moderator;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppProps {

    public static final String TELEGRAM_BOT_TOKEN = "${telegram.bot.token}";
    public static final String TELEGRAM_BOT_USERNAME = "${telegram.bot.username}";
    public static final String MODERATOR_STOP_WORDS_SPAM_BADWORD_INAPPROPRIATE = "${moderator.stop.words:spam,badword,inappropriate}";

}
