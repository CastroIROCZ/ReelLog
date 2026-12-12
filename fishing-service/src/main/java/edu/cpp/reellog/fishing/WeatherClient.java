package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
class WeatherClient {
    private final RestClient http = HttpClients.create();
    private final ConcurrentHashMap<String, Cached> cache = new ConcurrentHashMap<>();

    Weather conditions(Lake lake) {
        return cache.compute(
                        lake.id(),
                        (id, old) ->
                                old != null && old.until.isAfter(Instant.now())
                                        ? old
                                        : new Cached(Instant.now().plusSeconds(300), load(lake)))
                .value;
    }

    private Weather load(Lake lake) {
        try {
            JsonNode root =
                    http.get()
                            .uri(
                                    "https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,wind_speed_10m,precipitation&temperature_unit=fahrenheit&wind_speed_unit=mph&precipitation_unit=inch&timezone=America/Los_Angeles",
                                    lake.latitude(),
                                    lake.longitude())
                            .retrieve()
                            .body(JsonNode.class);
            JsonNode c = root.path("current");
            if (!c.path("temperature_2m").isNumber()
                    || !c.path("wind_speed_10m").isNumber()
                    || !c.path("precipitation").isNumber())
                throw new IllegalStateException("Missing weather");
            return new Weather(
                    true,
                    c.path("temperature_2m").asDouble(),
                    c.path("wind_speed_10m").asDouble(),
                    c.path("precipitation").asDouble(),
                    c.path("time").asText());
        } catch (RuntimeException ex) {
            return new Weather(false, null, null, null, null);
        }
    }

    record Weather(
            boolean available,
            Double temperatureF,
            Double windMph,
            Double precipitationIn,
            String localTime) {}

    private record Cached(Instant until, Weather value) {}
}
