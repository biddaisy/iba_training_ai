/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.moderator.telegram;

import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.moderator.mongo.document.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Optional;

/**
 * Handles incoming Telegram messages and evaluation responses for the Moderator Bot.
 * This component serves as the main coordinator between Telegram servers and the application's
 * internal services, processing incoming messages and sending responses back to users.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ModeratorBotHandler {

    private final ChatMessageService chatMessageService;

    /**
     * Processes incoming Telegram updates containing messages.
     * Validates message content and initiates the moderation pipeline.
     *
     * @param update the Telegram update object to process
     */
    public void handleIncomingMessage(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            Message telegramMsg = update.getMessage();

            try {
                // Process and save to MongoDB, send to Kafka for evaluation
                ChatMessage savedMessage = chatMessageService.processIncomingMessage(telegramMsg);

                log.info("Processed message from user: {}, messageId: {}", telegramMsg.getFrom().getUserName(), savedMessage.getMessageId());

            } catch (Exception e) {
                log.error("Error processing message from user: {}", telegramMsg.getFrom().getUserName(), e);
            }
        }
    }

    /**
     * Handle evaluation response from Kafka and send result to user
     *
     * @param evaluationResponse the evaluation result from Kafka
     * @return Optional containing DeleteSendPair if message is rejected, otherwise empty
     */
    public Optional<DeleteSendPair> handleEvaluationResponse(MessageEvaluationResponse evaluationResponse) {

        ChatMessage chatMessage = chatMessageService.processEvaluationResponse(evaluationResponse);

        if (chatMessage != null && chatMessage.isRejected()) {

            log.info("Message {} rejected", chatMessage.getMessageId());

            return Optional.of(
                    new DeleteSendPair(
                            getDeleteMessage(chatMessage),
                            getReplyMessage(chatMessage.getChatId())
                    )
            );
        }

        return Optional.empty();
    }

    private static DeleteMessage getDeleteMessage(ChatMessage chatMessage) {
        DeleteMessage deleteMessage = new DeleteMessage();
        deleteMessage.setChatId(chatMessage.getChatId().toString());
        deleteMessage.setMessageId(chatMessage.getMessageId());
        return deleteMessage;
    }

    private SendMessage getReplyMessage(Long chatId) {
        return new SendMessage(
                chatId.toString(),
                "Message deleted as it did not pass moderation."
        );
    }
}