package eu.ibagroup.moderator.mongo.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StopWordFetcherSpring implements StopWordFetcher {

    private final StopWordMongoRepository stopWordMongoRepository;

    @Override
    public Map<Long, List<String>> fetchStopWords() {
        return stopWordMongoRepository.findAll().stream()
                .filter(stopWord -> stopWord.chatId() != null)
                .collect(Collectors.groupingBy(
                        StopWord::chatId,
                        Collectors.mapping(
                                stopWord -> stopWord.word().toLowerCase(),
                                Collectors.toList()
                        )
                ));
    }
}
