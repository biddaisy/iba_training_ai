DOCKER used by brokers + Docker clients (kafka1:29092, kafka2:29092)

EXTERNAL used by your host machine (localhost:9092 and localhost:9094)

CONTROLLER reserved for quorum (required in KRaft mode)

For Kafka UI (in Docker network):

  kafka-ui:
    image: provectuslabs/kafka-ui:latest
    container_name: kafka-ui
    environment:
      KAFKA_CLUSTERS_0_NAME: "local-kraft-cluster"
      KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: "kafka1:29092,kafka2:29092"
      DYNAMIC_CONFIG_ENABLED: "true"
    ports:
      - "8080:8080"
    depends_on:
      - kafka1
      - kafka2
    networks:
      - kafka-network

With this setup:

From host machine you connect with:

localhost:9092 (broker 1)

localhost:9094 (broker 2)

From Docker (e.g., Kafka UI, other services in same network) you connect with:

kafka1:29092,kafka2:29092