package eu.ibagroup.moderator.mongo.repository;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "stop_words")
public record StopWord(
        Long chatId,
        String word
) {}
