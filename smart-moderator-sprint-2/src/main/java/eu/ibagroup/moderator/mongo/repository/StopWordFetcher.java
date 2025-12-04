package eu.ibagroup.moderator.mongo.repository;

import java.util.List;
import java.util.Map;

public interface StopWordFetcher {

    Map<Long, List<String>> fetchStopWords();
}
