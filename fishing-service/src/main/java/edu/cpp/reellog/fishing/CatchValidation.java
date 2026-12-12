package edu.cpp.reellog.fishing;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;

@Component
class CatchValidation {
    // chain of responsibility: each handler validates its own concern
    abstract static class Handler {
        private Handler next;

        Handler then(Handler handler) {
            next = handler;
            return handler;
        }

        final void check(DiaryInput i) {
            validate(i);
            if (next != null) next.check(i);
        }

        abstract void validate(DiaryInput i);
    }

    static class Required extends Handler {
        final LakeCatalog catalog;

        Required(LakeCatalog catalog) {
            this.catalog = catalog;
        }

        void validate(DiaryInput i) {
            if (i == null
                    || !catalog.contains(i.lakeId())
                    || blank(i.species())
                    || blank(i.bait())
                    || i.caughtDate() == null
                    || i.released() == null)
                fail("Lake, species, date, bait and kept/released are required");
        }
    }

    static class Measurements extends Handler {
        void validate(DiaryInput i) {
            if (i.weight() != null
                    && (!Double.isFinite(i.weight()) || i.weight() <= 0 || i.weight() > 2000))
                fail("Weight must be positive and at most 2000 lb");
            if (i.arrivalTime() != null
                    && i.catchTime() != null
                    && i.catchTime().isBefore(i.arrivalTime()))
                fail("Catch time cannot precede arrival (same-day trips only)");
            if (i.caughtDate().isAfter(LocalDate.now(ZoneId.of("America/Los_Angeles"))))
                fail("Catch date cannot be in the future");
        }
    }

    static class TextLimits extends Handler {
        void validate(DiaryInput i) {
            if (longer(i.species(), 120)
                    || longer(i.bait(), 255)
                    || longer(i.nickname(), 120)
                    || longer(i.notes(), 2000))
                fail("One or more text fields exceed the length limit");
        }
    }

    private final Handler first;

    CatchValidation(LakeCatalog catalog) {
        first = new Required(catalog);
        first.then(new Measurements()).then(new TextLimits());
    }

    void validate(DiaryInput i) {
        first.check(i);
    }

    static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    static boolean longer(String s, int max) {
        return s != null && s.length() > max;
    }

    static void fail(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
