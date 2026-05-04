package fel.cvut.nss.loan_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * @author Matěj Kovařík
 */
@Configuration
public class KafkaConfig {

    @Value("${loan-service.kafka.topic}")
    private String topicName;

    @Bean
    public NewTopic loanEventsTopic() {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
