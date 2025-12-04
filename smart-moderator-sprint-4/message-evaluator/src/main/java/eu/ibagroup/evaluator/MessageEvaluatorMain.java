/*
 * IBA Java Workshop v4.0
 */
package eu.ibagroup.evaluator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

/**
 * Main message evaluator application class.
 * Starts Spring Boot application for the message evaluation service.
 * This service processes message evaluation requests from Kafka and returns moderation decisions.
 *
 * @author Mikalai Zaikin (mzaikin@ibagroup.eu)
 * @since 3Q2025
 */
@SpringBootApplication
@Slf4j
@PropertySource(value = {"application-common.properties", "application.properties"})
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageEvaluatorMain {

    static void main(String[] args) {
        SpringApplication application = new SpringApplication(MessageEvaluatorMain.class);
        application.setWebApplicationType(WebApplicationType.NONE); // No web environment
        application.run(args);
    }
}