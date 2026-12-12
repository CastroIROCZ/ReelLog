package edu.cpp.reellog.fishing;

import edu.cpp.reellog.contracts.Broker;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "reellog.outbox.enabled", havingValue = "true", matchIfMissing = true)
class OutboxRelay {
    private static final org.slf4j.Logger log =
            org.slf4j.LoggerFactory.getLogger(OutboxRelay.class);
    private final OutboxRepository repository;
    private final RabbitTemplate rabbit;

    OutboxRelay(OutboxRepository repository, RabbitTemplate rabbit) {
        this.repository = repository;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelay = 3000, initialDelay = 2000)
    void relay() {
        for (OutboxMessage row : repository.findTop20ByOrderByIdAsc()) {
            try {
                CorrelationData correlation =
                        new CorrelationData("outbox-" + row.id + "-" + java.util.UUID.randomUUID());
                Message msg =
                        MessageBuilder.withBody(row.payload.getBytes(StandardCharsets.UTF_8))
                                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                                .build();
                rabbit.send(Broker.EXCHANGE, Broker.KEY, msg, correlation);
                if (!correlation.getFuture().get(5, TimeUnit.SECONDS).isAck()
                        || correlation.getReturned() != null)
                    throw new IllegalStateException("Broker did not accept event");
                repository.deleteById(row.id);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ex) {
                log.warn("Outbox pending; will retry: {}", ex.getMessage());
                return;
            }
        }
    }
}
