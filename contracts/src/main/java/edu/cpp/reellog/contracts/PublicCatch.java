package edu.cpp.reellog.contracts;

import java.time.*;

public record PublicCatch(
        String id,
        String username,
        String lakeId,
        String species,
        LocalDate caughtDate,
        String bait,
        boolean released,
        String nickname,
        Double weight,
        Long minutes,
        boolean hasPhoto,
        Instant publishedAt) {}
