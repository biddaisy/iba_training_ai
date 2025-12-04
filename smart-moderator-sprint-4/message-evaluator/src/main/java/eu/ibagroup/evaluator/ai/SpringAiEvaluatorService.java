package eu.ibagroup.evaluator.ai;

import eu.ibagroup.evaluator.EvaluatorException;
import eu.ibagroup.evaluator.mongo.repository.RuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("springAiEvaluatorService")
@Slf4j
@Primary
public class SpringAiEvaluatorService extends AbstractAiMessageEvaluator {

    private final DeepSeekChatModel deepSeekChatModel;

    public SpringAiEvaluatorService(
            RuleRepository ruleRepository,
            DeepSeekChatModel deepSeekChatModel
    ) {
        super(ruleRepository);
        this.deepSeekChatModel = deepSeekChatModel;
    }

    @Override
    protected String classify(String rule, String text) {
        try {
            log.debug("Classifying message with rule: {} and text: {}", rule, text);

            // a) Create SystemMessage with the moderation instructions
            SystemMessage systemMessage = new SystemMessage(AIMessage.SYSTEM_MSG);

            // b) Create UserMessage with the specific rule and text to evaluate
            UserMessage userMessage = new UserMessage(AIMessage.USER_MSG.formatted(rule, text));

            // c) Create Prompt from both messages
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

            // d) Call the chat model
            ChatResponse response = deepSeekChatModel.call(prompt);

            // e) Extract and return the result safely
            if (response.getResults().isEmpty()) {
                log.error("Empty response from DeepSeek API with rule: {} and text: {}", rule, text);
                throw new EvaluatorException("Empty response from DeepSeek API");
            }
            String result = getResult(response);

            log.info("Received DeepSeek with rule: {} and text: {} response: {}", rule, text, response);
            log.debug("AI classification result: {}", result);

            return result != null ? result.trim() : "";

        } catch (Exception e) {
            log.error("Error during AI classification with rule: {} and text: {}", rule, text, e);
            throw new EvaluatorException("AI classification failed", e);
        }
    }

    private static String getResult(ChatResponse response) {
        return response.getResults().getFirst().getOutput().getText();
    }

}
