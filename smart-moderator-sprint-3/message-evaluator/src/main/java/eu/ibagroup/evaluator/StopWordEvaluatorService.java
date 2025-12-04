/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator;

import eu.ibagroup.common.kafka.EvaluationStatus;
import eu.ibagroup.common.kafka.MessageEvaluationRequest;
import eu.ibagroup.common.kafka.MessageEvaluationResponse;
import eu.ibagroup.evaluator.mongo.repository.StopWordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Evaluates messages by checking for stop words loaded from MongoDB.
 * Each chatId has its own stop-word set cached in memory.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@Component("stopWordEvaluator")
@Slf4j
@RequiredArgsConstructor
public class StopWordEvaluatorService implements MessageEvaluator {

    private final StopWordRepository stopWordRepository;

    @Override
    public MessageEvaluationResponse evaluate(MessageEvaluationRequest request) {
        Long chatId = request.getChatId(); // assuming field exists

        Set<String> wordsInMessage = getWordsInMessage(request);

        // Lazy-load stop words per chatId
        Set<String> stopWords = stopWordRepository.getStopWords(chatId);

        boolean hasStopWord = hasStopWord(stopWords, wordsInMessage);

        EvaluationStatus verdict = hasStopWord ? EvaluationStatus.REJECTED : EvaluationStatus.ACCEPTED;

        log.info("Chat {}, evaluated message '{}', result={}", chatId, request.getText(), verdict);

        return new MessageEvaluationResponse(request.getId(), request.getChatId(), verdict);
    }

    private static boolean hasStopWord(Set<String> stopWords, Set<String> wordsInMessage) {
        return stopWords.stream()
                .anyMatch(wordsInMessage::contains);
    }

    private static Set<String> getWordsInMessage(MessageEvaluationRequest request) {
        return Arrays.stream(request.getText().toLowerCase().split("\\W+")) // separator any non-word character(s)
                .filter(w -> !w.isBlank())
                .collect(Collectors.toSet());
    }
}