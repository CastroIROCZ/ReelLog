package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.*;

import org.springframework.stereotype.Component;

import java.time.*;
import java.util.*;

@Component
class LeaderboardCalculator {
    static final ZoneId PACIFIC = ZoneId.of("America/Los_Angeles");

    List<Rank> calculate(List<PublicCatch> posts, YearMonth month) {
        Map<String, Long> counts = new HashMap<>();
        for (PublicCatch post : posts) {
            if (YearMonth.from(post.caughtDate()).equals(month))
                counts.merge(post.username(), 1L, Long::sum);
        }
        var sorted = new ArrayList<>(counts.entrySet());
        sorted.sort(
                Map.Entry.<String, Long>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()));
        List<Rank> ranks = new ArrayList<>();
        long previous = -1;
        int rank = 0;
        for (int i = 0; i < sorted.size(); i++) {
            var entry = sorted.get(i);
            if (entry.getValue() != previous) rank = i + 1;
            ranks.add(new Rank(rank, entry.getKey(), entry.getValue()));
            previous = entry.getValue();
        }
        return ranks;
    }
}
