package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.PublicCatch;

import java.time.*;
import java.util.List;

// strategy pattern: select the time filtering algorithm at runtime
interface FeedFilter {
    boolean includes(PublicCatch p, Instant now);

    default List<PublicCatch> filter(List<PublicCatch> posts, Instant now) {
        return posts.stream().filter(p -> includes(p, now)).toList();
    }

    record Recent(Duration duration) implements FeedFilter {
        public boolean includes(PublicCatch p, Instant now) {
            return !p.publishedAt().isBefore(now.minus(duration)) && !p.publishedAt().isAfter(now);
        }
    }

    class All implements FeedFilter {
        public boolean includes(PublicCatch p, Instant now) {
            return !p.publishedAt().isAfter(now);
        }
    }

    static FeedFilter select(String window) {
        return switch (window) {
            case "24h" -> new Recent(Duration.ofHours(24));
            case "7d" -> new Recent(Duration.ofDays(7));
            case "30d" -> new Recent(Duration.ofDays(30));
            case "all" -> new All();
            default -> throw new IllegalArgumentException("Unknown time window");
        };
    }
}
