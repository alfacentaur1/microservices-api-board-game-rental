package fel.cvut.nss.loan_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration class for creating Kafka topics on application startup.
 * Ensures the necessary topics for loan and payment events exist.
 */
@Configuration
public class KafkaConfig {

    @Value("${loan-service.kafka.loan-topic}")
    private String loanTopicName;

    @Value("${loan-service.kafka.payment-topic}")
    private String paymentTopicName;

    /**
     * Creates the loan-events topic using the name from application properties.
     *
     * @return the configured NewTopic instance for loan-events
     */
    @Bean
    public NewTopic loanEventsTopic() {
        return TopicBuilder.name(loanTopicName)
                .partitions(1)
                .replicas(1)
                .build();
    }

    /**
     * Creates the payment-events topic using the name from application properties.
     *
     * @return the configured NewTopic instance for payment-events
     */
    @Bean
    public NewTopic paymentEventsTopic() {
        return TopicBuilder.name(paymentTopicName)
                .partitions(1)
                .replicas(1)
                .build();
    }
}