package edu.cpp.reellog.fishing;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api")
class FishingController {
    private final FishingFacade facade;

    FishingController(FishingFacade facade) {
        this.facade = facade;
    }

    @GetMapping("/session")
    Map<String, String> session(Principal p, CsrfToken token) {
        return Map.of(
                "username",
                p.getName(),
                "csrfToken",
                token.getToken(),
                "csrfHeader",
                token.getHeaderName());
    }

    @GetMapping("/lakes")
    List<Lake> lakes() {
        return facade.lakes();
    }

    @GetMapping("/lakes/{id}")
    Lake lake(@PathVariable String id) {
        return facade.lake(id);
    }

    @GetMapping("/lakes/{id}/stocking")
    StockingInfo stocking(@PathVariable String id) {
        return facade.stocking(id);
    }

    @GetMapping("/lakes/{id}/weather")
    WeatherClient.Weather weather(@PathVariable String id) {
        return facade.weather(id);
    }

    @GetMapping("/diary")
    List<DiaryView> diary(Principal p) {
        return facade.diary(p.getName());
    }

    @PostMapping(value = "/diary", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    DiaryView create(
            Principal p,
            @RequestPart("entry") DiaryInput input,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return facade.save(p.getName(), null, input, photo);
    }

    @PutMapping(value = "/diary/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    DiaryView edit(
            Principal p,
            @PathVariable String id,
            @RequestPart("entry") DiaryInput input,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return facade.save(p.getName(), id, input, photo);
    }

    @PatchMapping("/diary/{id}/visibility")
    DiaryView visibility(Principal p, @PathVariable String id, @RequestBody Visibility visibility) {
        if (visibility.publicEntry() == null) CatchValidation.fail("Visibility is required");
        return facade.visibility(p.getName(), id, visibility.publicEntry());
    }

    record Visibility(Boolean publicEntry) {}

    @DeleteMapping("/diary/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(Principal p, @PathVariable String id) {
        facade.delete(p.getName(), id);
    }

    @GetMapping("/photos/{id}")
    ResponseEntity<byte[]> photo(Principal p, @PathVariable String id) {
        var image = facade.photo(p.getName(), id);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(image.type()))
                .body(image.bytes());
    }

    @GetMapping("/community/posts")
    JsonNode posts(
            @RequestParam(defaultValue = "") String lakeId,
            @RequestParam(defaultValue = "7d") String window) {
        return facade.posts(lakeId, window);
    }

    @GetMapping("/community/lakes/{id}/leaderboard")
    JsonNode leaders(@PathVariable String id) {
        return facade.leaderboard(id);
    }
}
