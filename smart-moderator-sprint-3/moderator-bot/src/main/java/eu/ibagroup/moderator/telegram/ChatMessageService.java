/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import eu.ibagroup.common.kafka.EvaluationStatus;
import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.moderator.kafka.producer.EvaluationRequestProducer;
import eu.ibagroup.moderator.mongo.document.ChatMessage;
import eu.ibagroup.moderator.mongo.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.util.Optional;

/**
 * Service for managing chat message processing pipeline.
 * Handles conversion from Telegram messages to domain entities,
 * persistence in MongoDB, and initiation of evaluation process.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final EvaluationRequestProducer evaluationRequestProducer;

    /**
     * Save incoming Telegram message and send for evaluation
     */
    public ChatMessage processIncomingMessage(Message telegramMsg) {

        // Convert to domain entity
        ChatMessage message = createFromTelegramMessage(telegramMsg);

        // Save to MongoDB
        messageRepository.save(message);
        log.info("Saved Telegram message to MongoDB: {}", message.getId());

        // Send to the topic for evaluation
        sendForEvaluation(message);

        return message;
    }

    public ChatMessage processEvaluationResponse(MessageEvaluationResponse evaluationResponse) {
        String id = evaluationResponse.getId();

        ChatMessage chatMessage = messageRepository.findById(id).orElse(null);

        if (chatMessage == null) {
            log.error("ChatMessage with id {} not found for evaluation response", id);
            return null;
        }

        ChatMessage.MessageStatus newStatus = evaluationResponse.getStatus() == EvaluationStatus.ACCEPTED
                ? ChatMessage.MessageStatus.APPROVED
                : ChatMessage.MessageStatus.REJECTED;

        chatMessage.setStatus(newStatus);

        return chatMessage;
    }

    /**
     * Convert Telegram API message to our domain entity
     */
    private ChatMessage createFromTelegramMessage(Message telegramMsg) {
        return new ChatMessage(
                telegramMsg.getMessageId(),
                telegramMsg.getChatId(),
                telegramMsg.getFrom().getId(),
                telegramMsg.getText()
        );
    }

    /**
     * Send message for evaluation and update status
     */
    private void sendForEvaluation(ChatMessage message) {
        try {
            // Convert to evaluation request
            MessageEvaluationRequest request = message.toEvaluationRequest();

            // Send to Kafka
            evaluationRequestProducer.sendEvaluationRequest(request);

            // Update status in MongoDB
            message.setStatus(ChatMessage.MessageStatus.EVALUATION_REQUESTED);
            messageRepository.save(message);

            log.info("Sent message for evaluation: {}", message.getId());

        } catch (Exception e) {
            log.error("Failed to send message for evaluation: {}", message.getId(), e);
            message.setStatus(ChatMessage.MessageStatus.ERROR);
            messageRepository.save(message);
        }
    }

}