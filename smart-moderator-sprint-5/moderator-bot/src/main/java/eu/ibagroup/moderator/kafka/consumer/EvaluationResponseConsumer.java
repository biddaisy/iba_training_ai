package eu.ibagroup.moderator.kafka.consumer;

import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.moderator.telegram.ModeratorBot;
import eu.ibagroup.moderator.telegram.ModeratorBotHandler;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@Slf4j
public class EvaluationResponseConsumer {

    @Getter // Required for {@link #consume(MessageEvaluationResponse)} method annotation
    private final String topicName;

    @Getter // Required for {@link #consume(MessageEvaluationResponse)} method annotation
    private final String groupId;

    private final ModeratorBotHandler moderatorBotHandler;
    private final ModeratorBot moderatorBot;

    public EvaluationResponseConsumer(
            @Value("${kafka.topics.message-evaluation-responses}") String topicName,
            @Value("${kafka.moderator.group-id}") String groupId,
            ModeratorBotHandler moderatorBotHandler,
            ModeratorBot moderatorBot
    ) {
        this.topicName = topicName;
        this.groupId = groupId;
        this.moderatorBotHandler = moderatorBotHandler;
        this.moderatorBot = moderatorBot;
    }

    @KafkaListener(topics = "#{__listener.topicName}", groupId = "#{__listener.groupId}")
    public void consume(MessageEvaluationResponse response) {
        try {
            log.info("Received message {} from Kafka", response.getId());

            moderatorBotHandler
                    .handleEvaluationResponse(response)
                    .ifPresentOrElse(
                            deleteSendPair -> {
                                DeleteMessage deleteMessage = deleteSendPair.deleteMessage();
                                SendMessage replyMessage = deleteSendPair.replyMessage();

                                sendDeleteMessage(deleteMessage);
                                sendReplyMessage(replyMessage, deleteMessage);
                            },
                            // Handle case when Optional is EMPTY
                            () -> log.warn("No action required for message {}", response.getId())
                    );
        } catch (Exception e) {
            log.error("Error processing message {}: {}", response.getId(), e.getMessage(), e);
            throw e; // keep rethrowing so DefaultErrorHandler catches it
        }
    }

    private void sendReplyMessage(SendMessage replyMessage, DeleteMessage deleteMessage) {
        try {
            moderatorBot.execute(replyMessage);
        } catch (TelegramApiException e) {
            log.error("Error replying on deleting messageId: {} in chatId: {}", deleteMessage.getMessageId(), replyMessage.getChatId(), e);
        }
    }

    private void sendDeleteMessage(DeleteMessage deleteMessage) {
        Integer messageId = deleteMessage.getMessageId();
        String chatId = deleteMessage.getChatId();

        try {
            moderatorBot.execute(deleteMessage);
            log.info("Deleted messageId: {} in chatId: {} as per evaluation response", messageId, chatId);
        } catch (Exception e) {
            log.error("Error deleting messageId: {} in chatId: {}", messageId, chatId, e);
        }
    }
}
