package edu.cpp.reellog.fishing;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.cpp.reellog.contracts.CatchEvent;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.*;

@SpringBootTest
@AutoConfigureMockMvc
class FishingAcceptanceTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired DiaryRepository diary;
    @Autowired OutboxRepository outbox;

    @BeforeEach
    void reset() {
        outbox.deleteAll();
        diary.deleteAll();
    }

    private MockMultipartFile entry(boolean visible) {
        return new MockMultipartFile(
                "entry",
                "entry.json",
                "application/json",
                ("""
 {"lakeId":"puddingstone","species":"Trout","caughtDate":"2025-01-01","bait":"Spoon","released":true,"arrivalTime":"08:00","catchTime":"09:30","notes":"private note","publicEntry":%s}
 """
                                .formatted(visible))
                        .getBytes());
    }

    private String create(boolean visible, boolean photo) throws Exception {
        var req = multipart("/api/diary").file(entry(visible));
        if (photo)
            req.file(
                    new MockMultipartFile(
                            "photo",
                            "fish.png",
                            "image/png",
                            new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10}));
        var response =
                mvc.perform(req.with(user("angler")).with(csrf()))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.minutes").value(90))
                        .andReturn();
        return mapper.readTree(response.getResponse().getContentAsString()).path("id").asText();
    }

    @Test
    void unauthenticatedApiIsDenied() throws Exception {
        mvc.perform(get("/api/diary")).andExpect(status().isUnauthorized());
    }

    @Test
    void realLoginAcceptsDemoCredentials() throws Exception {
        mvc.perform(
                        post("/login")
                                .param("username", "angler")
                                .param("password", "ReelLog123!")
                                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void catalogReturnsSupportedLakes() throws Exception {
        mvc.perform(get("/api/lakes").with(user("angler")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("puddingstone"));
    }

    @Test
    void privateEntryNeverEntersOutboxAndOtherUserCannotReadIt() throws Exception {
        String id = create(false, true);
        assertEquals(0, outbox.count());
        mvc.perform(get("/api/diary").with(user("river")))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/api/photos/" + id).with(user("river"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/photos/" + id).with(user("angler")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(delete("/api/diary/" + id).with(user("river")).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicEntryQueuesEventAndWithdrawalRedactsData() throws Exception {
        String id = create(true, true);
        assertEquals(1, outbox.count());
        var first =
                mapper.readValue(
                        outbox.findTop20ByOrderByIdAsc().getFirst().payload, CatchEvent.class);
        assertEquals(id, first.post().id());
        assertFalse(outbox.findTop20ByOrderByIdAsc().getFirst().payload.contains("private note"));
        mvc.perform(get("/api/photos/" + id).with(user("river"))).andExpect(status().isOk());
        mvc.perform(
                        patch("/api/diary/" + id + "/visibility")
                                .with(user("angler"))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"publicEntry\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicEntry").value(false));
        assertEquals(2, outbox.count());
        var last =
                mapper.readValue(
                        outbox.findTop20ByOrderByIdAsc().getLast().payload, CatchEvent.class);
        assertTrue(last.withdrawn());
        assertEquals(2, last.version());
        mvc.perform(get("/api/photos/" + id).with(user("river"))).andExpect(status().isNotFound());
    }

    @Test
    void deletePublicEntryQueuesWithdrawal() throws Exception {
        String id = create(true, false);
        mvc.perform(delete("/api/diary/" + id).with(user("angler")).with(csrf()))
                .andExpect(status().isNoContent());
        assertEquals(0, diary.count());
        assertEquals(2, outbox.count());
    }

    @Test
    void csrfIsRequiredForMutations() throws Exception {
        mvc.perform(multipart("/api/diary").file(entry(false)).with(user("angler")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCanEditEntry() throws Exception {
        String id = create(false, false);
        var edit =
                new MockMultipartFile(
                        "entry",
                        "entry.json",
                        "application/json",
                        new String(entry(false).getBytes()).replace("Trout", "Catfish").getBytes());
        mvc.perform(
                        multipart(org.springframework.http.HttpMethod.PUT, "/api/diary/" + id)
                                .file(edit)
                                .with(user("angler"))
                                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.species").value("Catfish"));
        assertEquals(1, diary.count());
        assertEquals(0, outbox.count());
    }
}
