package eu.ibagroup.evaluator.ai;

import eu.ibagroup.common.kafka.EvaluationStatus;
import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.evaluator.EvaluatorException;
import eu.ibagroup.evaluator.MessageEvaluator;
import eu.ibagroup.evaluator.mongo.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public abstract class AbstractAiMessageEvaluator implements MessageEvaluator {

    public static final String ACCEPTED_DECISION = "ACCEPTED";
    public static final String REJECTED_DECISION = "REJECTED";

    private final RuleRepository ruleRepository;

    /**
     * Evaluates incoming message via DeepSeek AI.
     */
    @Override
    public MessageEvaluationResponse evaluate(MessageEvaluationRequest request) {
        try {
            Optional<String> mbRule = ruleRepository.getRule(request.getChatId());

            EvaluationStatus status = mbRule
                    .map(rule -> getEvaluationStatus(request, rule))
                    .orElseGet(() -> getDefaultEvaluationStatus(request));

            return new MessageEvaluationResponse(request.getId(), request.getChatId(), status);
        } catch (Exception e) {
            log.error("Error evaluating message {}: {}", request.getId(), e.getMessage(), e);
            throw new EvaluatorException(e);
        }
    }

    private static EvaluationStatus getDefaultEvaluationStatus(MessageEvaluationRequest request) {
        EvaluationStatus evalStatus = EvaluationStatus.ACCEPTED;
        log.info("No evaluation rule was found for chat ID {}, defaulting to {}", request.getChatId(), evalStatus);

        return evalStatus;
    }

    private EvaluationStatus getEvaluationStatus(MessageEvaluationRequest request, String rule) {
        String classification = classify(rule, request.getText()).toUpperCase().trim();
        EvaluationStatus evalStatus = switch (classification) {
            case ACCEPTED_DECISION -> EvaluationStatus.ACCEPTED;
            case REJECTED_DECISION -> EvaluationStatus.REJECTED;
            default -> EvaluationStatus.REJECTED; // if in doubt - reject
        };

        log.info("DeepSeek evaluation completed for message {} (chat ID {}): {} -> {}", request.getId(), request.getChatId(), request.getText(), evalStatus);

        return evalStatus;
    }

    protected abstract String classify(String rule, String text);
}
