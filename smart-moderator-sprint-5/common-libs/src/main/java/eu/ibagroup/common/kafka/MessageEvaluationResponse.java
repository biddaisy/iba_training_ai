/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.common.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message evaluation response DTO.
 * Contains the result of message evaluation with the moderation decision.
 * Links back to the original request via the unique ID.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageEvaluationResponse {

    private String id; // unique ID

    private Long chatId; // TG chat ID

    private EvaluationStatus status;

}