package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.*;
import java.util.*;

@Component
class CdfwStockingAdapter {
    static final String URL =
            "https://services2.arcgis.com/Uq9r85Potqm3MfRV/arcgis/rest/services/biosds2897_fmu/FeatureServer/0";
    private final RestClient client = HttpClients.create();

    // adapter pattern: translate ArcGIS features into application stocking records
    List<StockingInfo.Plant> fetch(Lake lake) {
        String where =
                "UPPER(Counties) LIKE '%"
                        + lake.county().toUpperCase(Locale.ROOT)
                        + "%' AND Lat >= "
                        + (lake.latitude() - .15)
                        + " AND Lat <= "
                        + (lake.latitude() + .15)
                        + " AND Lon >= "
                        + (lake.longitude() - .15)
                        + " AND Lon <= "
                        + (lake.longitude() + .15);
        var uri =
                UriComponentsBuilder.fromUriString(URL + "/query")
                        .queryParam("where", "{where}")
                        .queryParam(
                                "outFields",
                                "WaterName,WeekOfPlantStart,AnnouncePeriod,FishType,Counties,Lat,Lon")
                        .queryParam("returnGeometry", "false")
                        .queryParam("f", "json")
                        .encode()
                        .buildAndExpand(where)
                        .toUri();
        return adapt(client.get().uri(uri).retrieve().body(JsonNode.class), lake);
    }

    List<StockingInfo.Plant> adapt(JsonNode root, Lake lake) {
        if (root == null
                || root.has("error")
                || !root.path("features").isArray()
                || root.path("exceededTransferLimit").asBoolean())
            throw new IllegalStateException("Incomplete or invalid CDFW response");
        Set<String> names = new HashSet<>();
        lake.aliases().forEach(n -> names.add(normalize(n)));
        names.add(normalize(lake.name()));
        List<StockingInfo.Plant> result = new ArrayList<>();
        for (JsonNode feature : root.path("features")) {
            JsonNode a = feature.path("attributes");
            if (!names.contains(normalize(a.path("WaterName").asText()))) continue;
            if (!a.path("Counties")
                    .asText()
                    .toLowerCase(Locale.ROOT)
                    .contains(lake.county().toLowerCase(Locale.ROOT))) continue;
            try {
                JsonNode d = a.path("WeekOfPlantStart");
                LocalDate week =
                        d.isNumber()
                                ? Instant.ofEpochMilli(d.asLong())
                                        .atZone(ZoneOffset.UTC)
                                        .toLocalDate()
                                : LocalDate.parse(d.asText().substring(0, 10));
                String period = a.path("AnnouncePeriod").asText();
                String status =
                        switch (period) {
                            case "past", "recent" -> "CDFW past listing (not confirmed)";
                            case "current", "future" -> "CDFW scheduled";
                            default -> "CDFW listed (status unknown)";
                        };
                result.add(
                        new StockingInfo.Plant(
                                week, a.path("FishType").asText("Unknown"), status, URL));
            } catch (RuntimeException ignored) {
                /* skip unusable date */
            }
        }
        return result.stream().distinct().toList();
    }

    private static String normalize(String n) {
        return n.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
