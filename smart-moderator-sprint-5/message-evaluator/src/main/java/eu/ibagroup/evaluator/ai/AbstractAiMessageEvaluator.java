/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator.ai;

import eu.ibagroup.common.kafka.EvaluationStatus;
import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.evaluator.EvaluatorException;
import eu.ibagroup.evaluator.MessageEvaluator;
import eu.ibagroup.evaluator.mongo.repository.RuleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.StructuredTaskScope;

/**
 * Abstract base class for AI message evaluators.
 * Contains common logic for fetching rules, evaluating messages,  and returning responses.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractAiMessageEvaluator implements MessageEvaluator {

    protected static final String REJECTED_DECISION = "REJECTED";

    protected final RuleRepository ruleRepository;

    /**
     * Evaluates incoming message via DeepSeek AI.
     */
    @Override
    public MessageEvaluationResponse evaluate(MessageEvaluationRequest request) {

        List<String> rules = ruleRepository.getRules(request.getChatId());

        if (rules.isEmpty()) {
            return new MessageEvaluationResponse(
                    request.getId(),
                    request.getChatId(),
                    EvaluationStatus.ACCEPTED
            );
        }

        try (
                var scope = StructuredTaskScope.open(
                StructuredTaskScope.Joiner.allUntil(AbstractAiMessageEvaluator::isRejected))
        ) {
            for (String rule : rules) {
                scope.fork(() -> getResult(request, rule));
            }

            scope.join();

            return new MessageEvaluationResponse(
                    request.getId(),
                    request.getChatId(),
                    scope.isCancelled() ? EvaluationStatus.REJECTED : EvaluationStatus.ACCEPTED
            );

        } catch (InterruptedException e) {
            log.error("Error evaluating message {}: {}", request.getId(), e.getMessage(), e);
            throw new EvaluatorException(e);
        }

    }

    private String getResult(MessageEvaluationRequest request, String rule) {
        return CompletableFuture.supplyAsync(() -> classify(rule, request.getText())).join();
    }

    private static boolean isRejected(StructuredTaskScope.Subtask<?> subtask) {
        return subtask.get().equals(REJECTED_DECISION);
    }

    protected abstract String classify(String rule, String text);
}
