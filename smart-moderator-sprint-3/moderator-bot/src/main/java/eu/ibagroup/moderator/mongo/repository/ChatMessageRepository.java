/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.mongo.repository;

import eu.ibagroup.moderator.mongo.document.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * MongoDB repository for {@link ChatMessage} documents.
 * Provides CRUD operations and query capabilities for chat message persistence.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
@Repository
public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    // Spring Data MongoDB will provide implementation automatically for basic operations
}