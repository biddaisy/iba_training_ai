FROM ibm-semeru-runtimes:open-jdk-25.0.0_36-jdk-jammy AS builder
WORKDIR /app
COPY ./ /app/

RUN apt-get update && \
    apt-get install -y --no-install-recommends dos2unix && \
    rm -rf /var/lib/apt/lists/*

RUN dos2unix mvnw && chmod +x mvnw

RUN ./mvnw clean package

FROM ibm-semeru-runtimes:open-jdk-25.0.0_36-jre-jammy
COPY --from=builder /app/target/*.jar app.jar

ENTRYPOINT ["java","-jar","/app.jar"]
