
package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.PublicCatch;
import edu.cpp.reellog.contracts.Rank;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
class LeaderboardCalculator {

    static final ZoneId PACIFIC =
            ZoneId.of("America/Los_Angeles");

    List<Rank> calculate(List<PublicCatch> posts, YearMonth month) {

        Map<String, Long> counts = countMonthlyCatches(posts, month);

        List<Map.Entry<String, Long>> sorted = sortCounts(counts);

        return assignRanks(sorted);
    }

    private Map<String, Long> countMonthlyCatches(
            List<PublicCatch> posts, YearMonth month) {

        Map<String, Long> counts = new HashMap<>();

        for (PublicCatch post : posts) {
            if (YearMonth.from(post.caughtDate()).equals(month)) {
                counts.merge(post.username(), 1L, Long::sum);
            }
        }

        return counts;
    }

    private List<Map.Entry<String, Long>> sortCounts(
            Map<String, Long> counts) {

        List<Map.Entry<String, Long>> sorted =
                new ArrayList<>(counts.entrySet());

        sorted.sort(Map.Entry.<String, Long>comparingByValue()
                .reversed()
                .thenComparing(Map.Entry.comparingByKey()));

        return sorted;
    }

    private List<Rank> assignRanks(
            List<Map.Entry<String, Long>> sorted) {

        List<Rank> ranks = new ArrayList<>();

        long previous = -1;
        int rank = 0;

        for (int i = 0; i < sorted.size(); i++) {

            Map.Entry<String, Long> entry = sorted.get(i);

            if (entry.getValue() != previous) {
                rank = i + 1;
            }

            ranks.add(new Rank(
                    rank, entry.getKey(), entry.getValue()));

            previous = entry.getValue();
        }

        return ranks;
    }
}
