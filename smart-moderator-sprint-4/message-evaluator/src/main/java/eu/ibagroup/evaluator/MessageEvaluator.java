/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator;

import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.common.kafka.MessageEvaluationResponse;

/**
 * Message evaluator interfaced defines the contract for evaluating messages for moderation purposes.
 * Implementations should provide the logic to analyze message content and determine acceptance status.
 *
 *  @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 *  @since 3Q2025
 */
public interface MessageEvaluator {

    MessageEvaluationResponse evaluate(MessageEvaluationRequest request);

}