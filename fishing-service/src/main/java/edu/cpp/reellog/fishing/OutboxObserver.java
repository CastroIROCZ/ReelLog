package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.cpp.reellog.contracts.CatchEvent;

import org.springframework.stereotype.Component;

@Component
class OutboxObserver implements CatchObserver {
    private final OutboxRepository repository;
    private final ObjectMapper mapper;

    OutboxObserver(OutboxRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public void changed(CatchEvent e) {
        try {
            repository.save(new OutboxMessage(mapper.writeValueAsString(e)));
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize event", ex);
        }
    }
}
