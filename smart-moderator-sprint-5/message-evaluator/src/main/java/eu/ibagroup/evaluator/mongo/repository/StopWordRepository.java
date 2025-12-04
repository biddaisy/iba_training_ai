/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.mongo.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import lombok.extern.slf4j.Slf4j;
import org.bson.BsonType;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for reading stop words from MongoDB using direct BSON driver.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Component
public class StopWordRepository {

    private final String mongoUri;
    private final String mongoDatabase;
    private final String mongoCollection;

    public StopWordRepository(
            @Value("${mongo.uri}")
            String mongoUri,
            @Value("${mongo.database}")
            String mongoDatabase,
            @Value("${mongo.collection.stop.words}")
            String mongoCollection
    ) {
        this.mongoUri = mongoUri;
        this.mongoDatabase = mongoDatabase;
        this.mongoCollection = mongoCollection;
    }

    // cache per chatId
    private final ConcurrentHashMap<Long, Set<String>> cache = new ConcurrentHashMap<>();

    /**
     * Retrieve stop words for a specific chatId.
     * If not cached, load from MongoDB and store in the cache.
     */
    public Set<String> getStopWords(Long chatId) {
        return cache.computeIfAbsent(chatId, this::loadStopWords);
    }

    /**
     * Load stop words from Mongo for a specific chatId
     */
    private Set<String> loadStopWords(Long chatId) {
        Set<String> words = new HashSet<>();

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoCollection<Document> documentMongoCollection = getDocumentMongoCollection(mongoClient);

            words.addAll(findAllWordsByFilter(
                    documentMongoCollection,
                    getFilter(chatId)
            ));

            log.info("Loaded {} stop words for chatId {} from MongoDB", words.size(), chatId);
        } catch (Exception e) {
            log.error("Error loading stop words for chatId {}", chatId, e);
        }

        return words;
    }

    private MongoCollection<Document> getDocumentMongoCollection(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(mongoDatabase);
        return db.getCollection(mongoCollection);
    }

    private static HashSet<String> findAllWordsByFilter(MongoCollection<Document> documentMongoCollection, Bson filter) {
        return documentMongoCollection.find(filter)
                .map(StopWordRepository::getWord)
                .map(String::toLowerCase)
                .into(new HashSet<>());
    }

    private static String getWord(Document doc) {
        return doc.getString("word").trim();
    }

    // filter by chatId and word is not null and not blank
    private static Bson getFilter(Long chatId) {
        return Filters.and(
                Filters.eq("chatId", chatId),
                Filters.exists("word", true),
                Filters.type("word", BsonType.STRING),               // ensure it's a string
                Filters.not(Filters.regex("word", "^\\s*$"))         // not null/blank/whitespace
        );
    }
}