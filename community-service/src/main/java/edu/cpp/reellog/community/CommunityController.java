package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api")
class CommunityController {
    private final CommunityService service;

    CommunityController(CommunityService service) {
        this.service = service;
    }

    @GetMapping("/posts")
    List<PublicCatch> posts(
            @RequestParam(defaultValue = "") String lakeId,
            @RequestParam(defaultValue = "7d") String window) {
        return filter(lakeId, window);
    }

    @GetMapping("/lakes/{id}/posts")
    List<PublicCatch> lakePosts(
            @PathVariable String id, @RequestParam(defaultValue = "7d") String window) {
        return filter(id, window);
    }

    @GetMapping("/lakes/{id}/leaderboard")
    CommunityService.Leaderboard leaderboard(@PathVariable String id) {
        return service.leaderboard(id);
    }

    @GetMapping("/lakes/{id}/leader")
    List<Rank> leader(@PathVariable String id) {
        return service.leaderboard(id).ranks().stream().filter(r -> r.rank() == 1).toList();
    }

    private List<PublicCatch> filter(String lake, String window) {
        try {
            return service.posts(lake, window);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid timeframe");
        }
    }
}
