/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.mongo.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for reading an evaluation rule from MongoDB using direct BSON driver.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Component
public class RuleRepository {

    private final String mongoUri;

    private final String mongoDatabase;

    private final String mongoCollection;

    // cache per chatId
    private final ConcurrentHashMap<Long, Optional<String>> cache = new ConcurrentHashMap<>();

    public RuleRepository(
            @Value("${mongo.uri}")
            String mongoUri,
            @Value("${mongo.database}")
            String mongoDatabase,
            @Value("${mongo.collection.evaluation.rules}")
            String mongoCollection
    ) {
        this.mongoUri = mongoUri;
        this.mongoDatabase = mongoDatabase;
        this.mongoCollection = mongoCollection;
    }

    /**
     * Retrieve evaluation rule (if any) for a specific chatId.
     * If not cached, load from MongoDB and store in the cache.
     */
    public Optional<String> getRule(Long chatId) {
        return cache.computeIfAbsent(chatId, this::loadEvaluationRule);
    }

    /**
     * Load evaluation rule from Mongo for a specific chatId
     */
    private Optional<String> loadEvaluationRule(Long chatId) {
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoCollection<Document> documentMongoCollection = getDocumentMongoCollection(mongoClient);

            // Find the first document matching the chatId and extract the rule
            Document document = documentMongoCollection.find(new Document("chatId", chatId)).first();

            if (document != null) {
                String rule = document.getString("rule");

                if (rule != null && !rule.isBlank()) {
                    log.info("Loaded evaluation rule for chatId {} from MongoDB", chatId);

                    return Optional.of(rule.trim());
                }
            }

            log.info("No evaluation rule found for chatId {}", chatId);
            return Optional.empty();

        } catch (Exception e) {
            log.error("Error loading evaluation rule for chatId {}", chatId, e);
            return Optional.empty();
        }
    }

    private MongoCollection<Document> getDocumentMongoCollection(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(mongoDatabase);
        return db.getCollection(mongoCollection);
    }
}