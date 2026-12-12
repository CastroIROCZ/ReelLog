package edu.cpp.reellog.fishing;

import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
class LakeInformation {
    private static final String OC_STOCK =
            "https://parks.oc.gov/news/2026-27-trout-stocking-schedule";
    private final CdfwStockingAdapter adapter;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    LakeInformation(CdfwStockingAdapter adapter) {
        this.adapter = adapter;
    }

    StockingInfo stocking(Lake lake) {
        return cache.compute(
                        lake.id(),
                        (key, old) ->
                                old != null && old.until.isAfter(Instant.now())
                                        ? old
                                        : new Cached(Instant.now().plusSeconds(300), load(lake)))
                .value;
    }

    private StockingInfo load(Lake lake) {
        var plants = new ArrayList<StockingInfo.Plant>();
        String status = "CDFW available";
        String message = "Dates are listed stocking weeks, not proof that fish were planted.";
        try {
            plants.addAll(adapter.fetch(lake));
        } catch (RuntimeException ex) {
            status = "CDFW unavailable";
            message =
                    "Live CDFW request failed. County schedule, if present, is still shown; past dates are not confirmed.";
        }
        for (LocalDate week : lake.countyStockingWeeks())
            plants.add(
                    new StockingInfo.Plant(
                            week, "Trout", "County scheduled (not confirmed)", OC_STOCK));
        LocalDate today = LocalDate.now(ZoneId.of("America/Los_Angeles"));
        var sorted =
                plants.stream()
                        .distinct()
                        .sorted(Comparator.comparing(StockingInfo.Plant::week).reversed())
                        .toList();
        var last =
                sorted.stream()
                        .filter(p -> p.week().plusDays(6).isBefore(today))
                        .findFirst()
                        .orElse(null);
        var next =
                sorted.stream()
                        .filter(p -> !p.week().plusDays(6).isBefore(today))
                        .min(Comparator.comparing(StockingInfo.Plant::week))
                        .orElse(null);
        return new StockingInfo(status, last, next, sorted, message);
    }

    private record Cached(Instant until, StockingInfo value) {}
}
