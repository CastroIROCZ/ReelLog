package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// facade pattern: one interface for the user-facing application
@Service
class FishingFacade {
    private final LakeCatalog lakes;
    private final LakeInformation information;
    private final WeatherClient weather;
    private final DiaryService diary;
    private final CommunityClient community;

    FishingFacade(
            LakeCatalog lakes,
            LakeInformation information,
            WeatherClient weather,
            DiaryService diary,
            CommunityClient community) {
        this.lakes = lakes;
        this.information = information;
        this.weather = weather;
        this.diary = diary;
        this.community = community;
    }

    List<Lake> lakes() {
        return lakes.all();
    }

    Lake lake(String id) {
        return lakes.get(id);
    }

    StockingInfo stocking(String id) {
        return information.stocking(lake(id));
    }

    WeatherClient.Weather weather(String id) {
        return weather.conditions(lake(id));
    }

    List<DiaryView> diary(String user) {
        return diary.list(user);
    }

    DiaryView save(String user, String id, DiaryInput input, MultipartFile photo) {
        return diary.save(user, id, input, photo);
    }

    DiaryView visibility(String user, String id, boolean visible) {
        return diary.visibility(user, id, visible);
    }

    void delete(String user, String id) {
        diary.delete(user, id);
    }

    DiaryService.Photo photo(String user, String id) {
        return diary.photo(user, id);
    }

    JsonNode posts(String lake, String window) {
        if (!lake.isBlank()) lake(lake);
        if (!List.of("24h", "7d", "30d", "all").contains(window))
            CatchValidation.fail("Invalid timeframe");
        return community.posts(lake, window);
    }

    JsonNode leaderboard(String id) {
        lake(id);
        return community.leaderboard(id);
    }
}
