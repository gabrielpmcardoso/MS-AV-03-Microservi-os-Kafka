package br.com.operadora.technical;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
@Configuration
public class KafkaConfig {
 @Bean NewTopic tecnico() { return TopicBuilder.name("chamado-tecnico").partitions(1).replicas(1).build(); }
 @Bean NewTopic financeiro() { return TopicBuilder.name("chamado-financeiro").partitions(1).replicas(1).build(); }
 // Não descarta chamados quando o banco fica temporariamente indisponível.
 @Bean DefaultErrorHandler kafkaErrorHandler() { return new DefaultErrorHandler(new FixedBackOff(3000, FixedBackOff.UNLIMITED_ATTEMPTS)); }
}
