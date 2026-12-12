package edu.cpp.reellog.fishing;

import java.time.LocalDate;
import java.util.List;

public record StockingInfo(
        String status, Plant last, Plant next, List<Plant> records, String message) {
    public record Plant(LocalDate week, String species, String status, String source) {}
}
