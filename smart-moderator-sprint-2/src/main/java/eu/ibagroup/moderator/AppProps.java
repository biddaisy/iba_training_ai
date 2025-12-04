package eu.ibagroup.moderator;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppProps {

    public static final String TELEGRAM_BOT_TOKEN = "${telegram.bot.token}";
    public static final String TELEGRAM_BOT_USERNAME = "${telegram.bot.username}";

    public static final String MONGODB_URI = "${spring.data.mongodb.uri}";

    public static final String MONGODB_DATABASE = "${spring.data.mongodb.database}";
    public static final String MONGODB_COLLECTION_STOP_WORDS = "${spring.data.mongodb.collection.stop_words}";

}
