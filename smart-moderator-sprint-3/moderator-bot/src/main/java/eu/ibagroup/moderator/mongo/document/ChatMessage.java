/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.mongo.document;

import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

/**
 * MongoDB document representing a chat message from Telegram.
 * Tracks the message lifecycle through various statuses and provides
 * conversion methods for evaluation requests.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
@Data
@Document(collection = "chat_messages")
public class ChatMessage {

    public enum MessageStatus {
        NEW,
        EVALUATION_REQUESTED,
        APPROVED,
        REJECTED,
        ERROR
    }

    @Id
    private String id; // Unique ID (MongoDB document ID)

    private Integer messageId;   // Telegram's message ID (unique within chat)
    private Long chatId;      // Telegram chat ID
    private Long userId;      // Telegram user ID
    private String text;      // Message content
    private MessageStatus status = MessageStatus.NEW;

    // Constructors
    private ChatMessage() {
        this.id = UUID.randomUUID().toString();
    }

    public ChatMessage(Integer messageId, Long chatId, Long userId, String text) {
        this();
        this.messageId = messageId;
        this.chatId = chatId;
        this.userId = userId;
        this.text = text;
    }

    public boolean isRejected() {
        return this.status == MessageStatus.REJECTED;
    }

    /**
     * Create evaluation request from this {@link ChatMessage}
     */
    public MessageEvaluationRequest toEvaluationRequest() {
        MessageEvaluationRequest request = new MessageEvaluationRequest();
        request.setId(this.id);
        request.setChatId(this.chatId);
        request.setText(this.text);
        return request;
    }
}