package com.example.order.it;

import com.example.order.api.dto.CreateOrderRequest;
import com.example.order.api.dto.OrderItemDto;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ContextConfiguration(initializers = KafkaIntegrationTest.Initializer.class)
public class KafkaIntegrationTest {

    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.1"));

    static {
        kafka.start();
    }

    public static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext ctx) {
            TestPropertyValues.of(
                    "spring.kafka.bootstrap-servers=" + kafka.getBootstrapServers(),
                    "app.kafka.topic=order.created"
            ).applyTo(ctx.getEnvironment());
        }
    }

    @Autowired
    private com.example.order.service.OrderService orderService;

    @Test
    void endToEnd_producesToKafka() {
        var req = new CreateOrderRequest(
                "c-9",
                List.of(new OrderItemDto("SKU-X", 1)),
                "TRY",
                new BigDecimal("50.00")
        );
        var res = orderService.create(req);

        var consumerProps = Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-consumer",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class,
                JsonDeserializer.TRUSTED_PACKAGES, "*"
        );
        var cf = new DefaultKafkaConsumerFactory<String, Object>(consumerProps);
        var consumer = cf.createConsumer();
        consumer.subscribe(List.of("order.created"));
        var records = consumer.poll(Duration.ofSeconds(5));
        boolean found = false;
        for (ConsumerRecord<String, Object> r : records) {
            if (r.key() != null && r.key().equals(res.orderId())) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Produced message should be found in topic");
        consumer.close();
    }
}
