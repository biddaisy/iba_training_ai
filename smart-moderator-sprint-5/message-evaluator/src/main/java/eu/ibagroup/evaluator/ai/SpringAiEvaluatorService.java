package eu.ibagroup.evaluator.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import eu.ibagroup.evaluator.mongo.repository.RuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Message evaluator that uses Spring AI for DeepSeek chat model integration.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Slf4j
@Primary
@Service("springAiEvaluator")
public class SpringAiEvaluatorService extends AbstractAiMessageEvaluator {

    private final DeepSeekChatModel chatModel;
    private static final ObjectMapper PRETTY_MAPPER = new ObjectMapper();

    static {
        PRETTY_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public SpringAiEvaluatorService(
            RuleRepository ruleRepository,
            DeepSeekChatModel chatModel
    ) throws JsonProcessingException {
        super(ruleRepository);
        this.chatModel = chatModel;
        // add more details to log
        logChatModel(chatModel);
    }

    private static void logChatModel(DeepSeekChatModel chatModel) throws JsonProcessingException {
        String dump = PRETTY_MAPPER.writeValueAsString(chatModel.getDefaultOptions());
        log.info("Spring AI DeepSeek model was configured with the following options: \n {}", dump);
    }

    @Override
    protected String classify(String rule, String text) {

        Message systemMessage = getSystemMessage();
        Message userMessage = getUserMessage(rule, text);

        Prompt prompt = getPrompt(systemMessage, userMessage);

        log.info("Sending Spring AI prompt to model {}: {}", chatModel, prompt);

        List<Generation> response = callChatModel(prompt);

        String result = getResult(response);

        log.info("Received Spring AI response: {}", response);

        return result;
    }

    private static String getResult(List<Generation> response) {
        return response.getFirst().getOutput().getText();
    }

    private List<Generation> callChatModel(Prompt prompt) {
        return chatModel.call(prompt).getResults();
    }

    private static Prompt getPrompt(Message systemMessage, Message userMessage) {
        return new Prompt(List.of(systemMessage, userMessage));
    }

    private static SystemMessage getSystemMessage() {
        return new SystemMessage(AIMessage.SYSTEM_MSG);
    }

    private static Message getUserMessage(String rule, String text) {
        PromptTemplate promptTemplate = new PromptTemplate(AIMessage.USER_MSG_TEMPLATE);
        return promptTemplate.createMessage(Map.of("rule", rule, "text", text));
    }
}