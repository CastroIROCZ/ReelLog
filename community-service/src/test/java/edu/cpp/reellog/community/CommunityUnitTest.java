package edu.cpp.reellog.community;

import static org.junit.jupiter.api.Assertions.*;

import edu.cpp.reellog.contracts.*;

import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.*;

class CommunityUnitTest {
    static PublicCatch post(String id, String owner, LocalDate date, Instant published) {
        return new PublicCatch(
                id,
                owner,
                "puddingstone",
                "Trout",
                date,
                "Spoon",
                true,
                null,
                null,
                null,
                false,
                published);
    }

    @Test
    void twentyFourHourFilterIncludesBoundary() {
        Instant now = Instant.parse("2026-12-10T12:00:00Z");
        var inside = post("1", "a", LocalDate.of(2026, 12, 9), now.minus(Duration.ofHours(24)));
        var outside =
                post(
                        "2",
                        "a",
                        LocalDate.of(2026, 12, 9),
                        now.minus(Duration.ofHours(24)).minusSeconds(1));
        assertEquals(
                List.of(inside), FeedFilter.select("24h").filter(List.of(inside, outside), now));
    }

    @Test
    void strategyWindowsDiffer() {
        Instant now = Instant.parse("2026-12-10T12:00:00Z");
        var p = post("1", "a", LocalDate.of(2026, 12, 1), now.minus(Duration.ofDays(10)));
        assertFalse(FeedFilter.select("7d").includes(p, now));
        assertTrue(FeedFilter.select("30d").includes(p, now));
        assertTrue(FeedFilter.select("all").includes(p, now));
    }

    @Test
    void invalidWindowRejected() {
        assertThrows(IllegalArgumentException.class, () -> FeedFilter.select("unknown"));
    }

    @Test
    void leaderboardUsesCatchMonthAndSharesTieRanks() {
        LocalDate dec = LocalDate.of(2026, 12, 1);
        Instant t = Instant.EPOCH;
        var posts =
                List.of(
                        post("1", "a", dec, t),
                        post("2", "b", dec, t),
                        post("3", "a", dec, t),
                        post("4", "b", dec, t),
                        post("5", "c", dec, t),
                        post("6", "c", dec.minusDays(1), t));
        assertEquals(
                List.of(new Rank(1, "a", 2), new Rank(1, "b", 2), new Rank(3, "c", 1)),
                new LeaderboardCalculator().calculate(posts, YearMonth.from(dec)));
    }

    @Test
    void emptyLeaderboard() {
        assertTrue(
                new LeaderboardCalculator().calculate(List.of(), YearMonth.of(2026, 12)).isEmpty());
    }

    @Test
    void pacificMonthBoundary() {
        assertEquals(
                YearMonth.of(2026, 11),
                YearMonth.from(
                        Instant.parse("2026-12-01T07:59:59Z")
                                .atZone(LeaderboardCalculator.PACIFIC)));
        assertEquals(
                YearMonth.of(2026, 12),
                YearMonth.from(
                        Instant.parse("2026-12-01T08:00:00Z")
                                .atZone(LeaderboardCalculator.PACIFIC)));
    }
}
