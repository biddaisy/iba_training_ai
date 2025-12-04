/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.common.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message evaluation request DTO.
 * Represents a message that needs to be evaluated for moderation purposes.
 * Contains the message content and associated chat information.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageEvaluationRequest {

    private String id; // unique ID

    private Long chatId; // TG chat ID

    private String text;

}