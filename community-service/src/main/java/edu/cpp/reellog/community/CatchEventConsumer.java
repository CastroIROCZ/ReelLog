package edu.cpp.reellog.community;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.cpp.reellog.contracts.*;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class CatchEventConsumer {
    private final CommunityRepository repository;
    private final ObjectMapper mapper;

    CatchEventConsumer(CommunityRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @RabbitListener(queues = Broker.QUEUE, concurrency = "1")
    @Transactional
    public void receive(org.springframework.amqp.core.Message message) throws java.io.IOException {
        apply(mapper.readValue(message.getBody(), CatchEvent.class));
    }

    // tombstones retain the version without retaining withdrawn public data
    @Transactional
    public void apply(CatchEvent event) {
        if (event.id() == null || event.id().isBlank() || event.version() < 1)
            throw new IllegalArgumentException("Invalid catch event");
        PublicCatch p = event.post();
        if (p != null
                && (!event.id().equals(p.id())
                        || p.username() == null
                        || p.lakeId() == null
                        || p.caughtDate() == null
                        || p.publishedAt() == null))
            throw new IllegalArgumentException("Invalid public catch");
        CommunityPost row =
                repository.findById(event.id()).orElseGet(() -> new CommunityPost(event.id()));
        if (event.version() <= row.eventVersion) return;
        row.apply(event.version(), p);
        repository.save(row);
    }
}
