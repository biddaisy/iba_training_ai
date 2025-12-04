package eu.ibagroup.moderator;

import eu.ibagroup.moderator.mongo.repository.StopWordFetcher;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Collections.emptyList;

@Service
@RequiredArgsConstructor
public class StopWordService {

    private final StopWordFetcher stopWordFetcher;

    private final ConcurrentHashMap<Long, List<String>> stopWords = new ConcurrentHashMap<>();

    private List<String> getStopWords(Long chatId) {
        return stopWords.computeIfAbsent(chatId, k -> emptyList());
    }

    public boolean hasStopWord(Long chatId, Set<String> words){
        return getStopWords(chatId).stream()
                .anyMatch(words::contains);
    }

    @PostConstruct
    private void loadStopWords2() {
        stopWords.putAll(stopWordFetcher.fetchStopWords());
    }

}
