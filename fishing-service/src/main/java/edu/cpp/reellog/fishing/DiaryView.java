package edu.cpp.reellog.fishing;

import java.time.*;

public record DiaryView(
        String id,
        String lakeId,
        String species,
        LocalDate caughtDate,
        String bait,
        boolean released,
        String nickname,
        Double weight,
        LocalTime arrivalTime,
        LocalTime catchTime,
        String notes,
        boolean publicEntry,
        Long minutes,
        boolean hasPhoto) {}
