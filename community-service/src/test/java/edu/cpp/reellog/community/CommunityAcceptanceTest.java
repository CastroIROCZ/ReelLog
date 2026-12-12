package edu.cpp.reellog.community;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.cpp.reellog.contracts.*;

import org.junit.jupiter.api.*;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.*;

@SpringBootTest
@AutoConfigureMockMvc
class CommunityAcceptanceTest {
    @Autowired MockMvc mvc;
    @Autowired CommunityRepository repository;
    @Autowired CatchEventConsumer consumer;
    @Autowired ObjectMapper mapper;

    @BeforeEach
    void reset() {
        repository.deleteAll();
    }

    private PublicCatch p(String id, String user, String lake, Instant posted) {
        return new PublicCatch(
                id,
                user,
                lake,
                "Trout",
                LocalDate.now(LeaderboardCalculator.PACIFIC),
                "Spoon",
                true,
                null,
                2.0,
                30L,
                false,
                posted);
    }

    private void event(String id, long version, PublicCatch p) throws Exception {
        consumer.receive(new Message(mapper.writeValueAsBytes(new CatchEvent(id, version, p))));
    }

    @Test
    void eventAppearsInPublicRestFeed() throws Exception {
        event("a", 1, p("a", "angler", "puddingstone", Instant.now()));
        mvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("angler"));
    }

    @Test
    void duplicateAndOldEventDoNotRecreateWithdrawnPost() throws Exception {
        var post = p("a", "angler", "puddingstone", Instant.now());
        event("a", 1, post);
        event("a", 1, post);
        assertEquals(1, repository.count());
        event("a", 2, null);
        event("a", 1, post);
        mvc.perform(get("/api/posts?window=all")).andExpect(content().json("[]"));
        assertNull(repository.findById("a").orElseThrow().username);
    }

    @Test
    void lakeAndTimeFiltersWork() throws Exception {
        event("a", 1, p("a", "angler", "puddingstone", Instant.now()));
        event("b", 1, p("b", "river", "gregory", Instant.now()));
        event("c", 1, p("c", "river", "puddingstone", Instant.now().minus(Duration.ofDays(10))));
        mvc.perform(get("/api/lakes/puddingstone/posts?window=7d"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/posts?lakeId=puddingstone&window=30d"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void leaderboardUpdatesAfterWithdrawal() throws Exception {
        event("a", 1, p("a", "angler", "puddingstone", Instant.now()));
        event("b", 1, p("b", "angler", "puddingstone", Instant.now()));
        event("c", 1, p("c", "river", "puddingstone", Instant.now()));
        mvc.perform(get("/api/lakes/puddingstone/leaderboard"))
                .andExpect(jsonPath("$.ranks[0].catches").value(2));
        event("b", 2, null);
        mvc.perform(get("/api/lakes/puddingstone/leader"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void invalidTimeframeReturnsBadRequest() throws Exception {
        mvc.perform(get("/api/posts?window=bad")).andExpect(status().isBadRequest());
    }
}
