package edu.cpp.reellog.fishing;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.cpp.reellog.contracts.CatchEvent;

import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

class DiaryUnitTest {
    private static DiaryInput input(
            Double weight, LocalTime arrival, LocalTime caught, boolean shared) {
        return new DiaryInput(
                "puddingstone",
                "Trout",
                LocalDate.of(2025, 1, 1),
                "Spoon",
                true,
                "Fish",
                weight,
                arrival,
                caught,
                "Private notes",
                shared,
                false);
    }

    @Test
    void builderIncludesOptionalFieldsAndDuration() {
        var i = input(2.2, LocalTime.of(8, 0), LocalTime.of(9, 30), true);
        var d =
                DiaryEntry.builder("id", "angler", i)
                        .details(i)
                        .publication(1, Instant.EPOCH)
                        .build();
        assertEquals(90L, d.minutes());
        assertEquals(2.2, d.view().weight());
        assertEquals("Fish", d.publicView().nickname());
        assertEquals("Private notes", d.view().notes());
    }

    @Test
    void missingTimesProduceNull() {
        var d = DiaryEntry.builder("id", "angler", input(null, null, null, false)).build();
        assertNull(d.minutes());
        assertFalse(d.publicEntry);
    }

    @Test
    void invalidWeightRejected() {
        var catalog = mock(LakeCatalog.class);
        when(catalog.contains("puddingstone")).thenReturn(true);
        assertThrows(
                ResponseStatusException.class,
                () -> new CatchValidation(catalog).validate(input(-1.0, null, null, false)));
    }

    @Test
    void reversedTimesRejected() {
        var catalog = mock(LakeCatalog.class);
        when(catalog.contains("puddingstone")).thenReturn(true);
        assertThrows(
                ResponseStatusException.class,
                () ->
                        new CatchValidation(catalog)
                                .validate(input(null, LocalTime.NOON, LocalTime.MIDNIGHT, false)));
    }

    @Test
    void unknownLakeRejected() {
        assertThrows(
                ResponseStatusException.class,
                () ->
                        new CatchValidation(mock(LakeCatalog.class))
                                .validate(input(null, null, null, false)));
    }

    @Test
    void validCatchAccepted() {
        var catalog = mock(LakeCatalog.class);
        when(catalog.contains("puddingstone")).thenReturn(true);
        assertDoesNotThrow(
                () -> new CatchValidation(catalog).validate(input(1.0, null, null, false)));
    }

    @Test
    void privateSubmissionDoesNotNotifyButWithdrawalDoes() {
        var repo = mock(DiaryRepository.class);
        when(repo.save(any(DiaryEntry.class))).thenAnswer(i -> i.getArgument(0));
        var observer = mock(CatchObserver.class);
        var s = new CatchSubmission.Private(repo, new CatchSubject(List.of(observer)));
        var d =
                DiaryEntry.builder("id", "angler", input(null, null, null, false))
                        .publication(2, null)
                        .build();
        s.submit(d, false);
        verifyNoInteractions(observer);
        s.submit(d, true);
        verify(observer).changed(new CatchEvent("id", 2, null));
    }

    @Test
    void publicSubmissionNotifiesObserver() {
        var repo = mock(DiaryRepository.class);
        when(repo.save(any(DiaryEntry.class))).thenAnswer(i -> i.getArgument(0));
        var observer = mock(CatchObserver.class);
        var s = new CatchSubmission.Public(repo, new CatchSubject(List.of(observer)));
        var d =
                DiaryEntry.builder("id", "angler", input(null, null, null, true))
                        .publication(1, Instant.EPOCH)
                        .build();
        s.submit(d, false);
        verify(observer).changed(new CatchEvent("id", 1, d.publicView()));
    }

    @Test
    void invalidPhotoRejected() {
        assertThrows(
                ResponseStatusException.class, () -> DiaryService.photoType("<html>".getBytes()));
    }

    @Test
    void pngSignatureAccepted() {
        assertEquals(
                "image/png",
                DiaryService.photoType(new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10}));
    }
}
