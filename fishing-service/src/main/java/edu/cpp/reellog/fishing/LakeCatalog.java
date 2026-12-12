package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Component
class LakeCatalog {
    private final List<Lake> lakes;

    LakeCatalog(ObjectMapper mapper) {
        try (var input = new ClassPathResource("lakes.json").getInputStream()) {
            lakes = List.copyOf(mapper.readValue(input, new TypeReference<List<Lake>>() {}));
        } catch (Exception ex) {
            throw new IllegalStateException("Lake catalog could not be loaded", ex);
        }
    }

    List<Lake> all() {
        return lakes;
    }

    boolean contains(String id) {
        return id != null && lakes.stream().anyMatch(l -> l.id().equals(id));
    }

    Lake get(String id) {
        return lakes.stream()
                .filter(l -> l.id().equals(id))
                .findFirst()
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lake not found"));
    }
}
