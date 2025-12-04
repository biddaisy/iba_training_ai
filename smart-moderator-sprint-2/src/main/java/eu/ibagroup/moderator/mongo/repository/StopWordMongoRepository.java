package eu.ibagroup.moderator.mongo.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StopWordMongoRepository extends MongoRepository<StopWord, String> {
}
