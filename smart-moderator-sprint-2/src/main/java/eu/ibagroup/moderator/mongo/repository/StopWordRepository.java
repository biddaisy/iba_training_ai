/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.mongo.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static eu.ibagroup.moderator.AppProps.*;

/**
 * Repository for reading stop words from MongoDB using direct BSON driver.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Profile("mongo-sync")
@Primary
public class StopWordRepository implements StopWordFetcher {

    private final StopWordMongoRepository stopWordMongoRepository;

    @Value(MONGODB_URI)
    private String mongoUri;

    @Value(MONGODB_DATABASE)
    private String mongoDatabase;

    @Value(MONGODB_COLLECTION_STOP_WORDS)
    private String mongoCollection;

    @Override
    public Map<Long, List<String>> fetchStopWords() {

        Map<Long, List<String>> stopWords = new HashMap<>();

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoCollection<Document> collection = getStopWordsMongoCollection(mongoClient);

            collection.find().forEach(d -> processWord(d, stopWords));

            stopWords.forEach(
                    (k, v) -> log.info("Loaded {} stop words from MongoDB for chatId {}", v.size(), k)
            );

            return stopWords;
        } catch (Exception e) {
            log.error("Error loading stop words", e);
            throw e;
        }
    }

    private MongoCollection<Document> getStopWordsMongoCollection(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(mongoDatabase);
        return db.getCollection(mongoCollection);
    }

    private void processWord(Document doc, Map<Long, List<String>> stopWords) {
        String word = doc.getString("word");
        Long chatId = doc.getLong("chatId");

        if (chatId != null && word != null && !word.isBlank()) {
            stopWords
                    .computeIfAbsent(chatId, k -> new ArrayList<>())
                    .add(word.toLowerCase().trim());
        }
    }
}