package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
class CommunityClient {
    private final RestClient client = HttpClients.create();
    private final String base;

    CommunityClient(@Value("${reellog.community-url}") String base) {
        this.base = base;
    }

    JsonNode posts(String lake, String window) {
        return get(base + "/api/posts?lakeId={lake}&window={window}", lake, window);
    }

    JsonNode leaderboard(String lake) {
        return get(base + "/api/lakes/{id}/leaderboard", lake);
    }

    private JsonNode get(String url, Object... variables) {
        try {
            return client.get().uri(url, variables).retrieve().body(JsonNode.class);
        } catch (org.springframework.web.client.RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Community service unavailable; try again shortly");
        }
    }
}
