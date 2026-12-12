package edu.cpp.reellog.fishing;

import java.time.LocalDate;
import java.util.List;

public record Lake(
        String id,
        String name,
        String county,
        double latitude,
        double longitude,
        List<String> aliases,
        String website,
        String feeSource,
        String fishingFee,
        String parkingFee,
        List<LocalDate> countyStockingWeeks) {}
