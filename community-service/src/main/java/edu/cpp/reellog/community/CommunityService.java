package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
class CommunityService {
    private final CommunityRepository repository;
    private final LeaderboardCalculator calculator;

    CommunityService(CommunityRepository repository, LeaderboardCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    private List<PublicCatch> load(String lake) {
        return (lake.isBlank()
                        ? repository.findByActiveTrueOrderByPublishedAtDesc()
                        : repository.findByActiveTrueAndLakeIdOrderByPublishedAtDesc(lake))
                .stream().map(CommunityPost::view).toList();
    }

    @Transactional(readOnly = true)
    List<PublicCatch> posts(String lake, String window) {
        return FeedFilter.select(window).filter(load(lake), Instant.now());
    }

    @Transactional(readOnly = true)
    Leaderboard leaderboard(String lake) {
        YearMonth month = YearMonth.now(LeaderboardCalculator.PACIFIC);
        return new Leaderboard(lake, month.toString(), calculator.calculate(load(lake), month));
    }

    record Leaderboard(String lakeId, String month, List<Rank> ranks) {}
}
