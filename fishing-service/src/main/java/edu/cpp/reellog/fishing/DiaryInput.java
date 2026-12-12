package edu.cpp.reellog.fishing;

import java.time.*;

public record DiaryInput(
        String lakeId,
        String species,
        LocalDate caughtDate,
        String bait,
        Boolean released,
        String nickname,
        Double weight,
        LocalTime arrivalTime,
        LocalTime catchTime,
        String notes,
        Boolean publicEntry,
        boolean removePhoto) {}
