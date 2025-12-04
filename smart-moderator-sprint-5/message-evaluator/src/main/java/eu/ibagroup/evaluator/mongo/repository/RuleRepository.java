/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.mongo.repository;

import com.mongodb.client.*;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.mongodb.client.model.Filters.*;
import static java.util.Collections.emptyList;

/**
 * Repository for reading an evaluation rule from MongoDB using direct BSON driver.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Component
public class RuleRepository {


    private static final String RULE = "rule";
    private static final String CHAT_ID = "chatId";

    private final String mongoUri;

    private final String mongoDatabase;

    private final String mongoCollection;

    // cache per chatId
    private final ConcurrentHashMap<Long, List<String>> cache = new ConcurrentHashMap<>();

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
        return cache
                .computeIfAbsent(chatId, this::loadEvaluationRules)
                .stream()
                .findFirst();
    }

    /**
     * Retrieve evaluation rules (if any) for a specific chatId.
     * If not cached, load from MongoDB and store in the cache.
     */
    public List<String> getRules(Long chatId) {
        return cache.computeIfAbsent(chatId, this::loadEvaluationRules);
    }

    /**
     * Load evaluation rule from Mongo for a specific chatId
     */
    private List<String> loadEvaluationRules(Long chatId) {
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoCollection<Document> documentMongoCollection = getDocumentMongoCollection(mongoClient);
            List<String> rules = fetchRules(chatId, documentMongoCollection);

            if (rules.isEmpty()) {
                log.info("No evaluation rules found for chatId {}", chatId);
            }

            return rules;
        } catch (Exception e) {
            log.error("Error loading evaluation rule for chatId {}", chatId, e);
            return emptyList();
        }
    }

    private MongoCollection<Document> getDocumentMongoCollection(MongoClient mongoClient) {
        MongoDatabase db = mongoClient.getDatabase(mongoDatabase);
        return db.getCollection(mongoCollection);
    }

    private static List<String> fetchRules(Long chatId, MongoCollection<Document> documentMongoCollection) {
        return documentMongoCollection
                .find(and(
                        filterByChatId(chatId),
                        exists(RULE, true),
                        ne(RULE, null),
                        ne(RULE, empty())
                ))
                .map(document -> document.getString(RULE))
                .into(new ArrayList<>());
    }

    private static Document filterByChatId(Long chatId) {
        return new Document(CHAT_ID, chatId);
    }

}