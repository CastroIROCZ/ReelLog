package edu.cpp.reellog.fishing;

import edu.cpp.reellog.contracts.PublicCatch;

import jakarta.persistence.*;

import java.time.*;

@Entity
@Table(name = "diary_entries")
class DiaryEntry {
    @Id String id;
    String owner, lakeId, species, bait, nickname;

    @Column(length = 2000)
    String notes;

    LocalDate caughtDate;
    LocalTime arrivalTime, catchTime;
    Double weight;
    boolean released, publicEntry;
    @Lob byte[] photo;
    String photoType;
    long eventVersion;
    Instant publishedAt;

    protected DiaryEntry() {}

    static Builder builder(String id, String owner, DiaryInput input) {
        return new Builder(id, owner, input);
    }

    // builder pattern: assemble required and optional catch data
    static class Builder {
        private final DiaryEntry entry = new DiaryEntry();

        Builder(String id, String owner, DiaryInput i) {
            entry.id = id;
            entry.owner = owner;
            entry.lakeId = i.lakeId();
            entry.species = i.species().strip();
            entry.caughtDate = i.caughtDate();
            entry.bait = i.bait().strip();
            entry.released = Boolean.TRUE.equals(i.released());
            entry.publicEntry = Boolean.TRUE.equals(i.publicEntry());
        }

        Builder details(DiaryInput i) {
            entry.nickname = i.nickname();
            entry.weight = i.weight();
            entry.arrivalTime = i.arrivalTime();
            entry.catchTime = i.catchTime();
            entry.notes = i.notes();
            return this;
        }

        Builder image(byte[] bytes, String type) {
            entry.photo = bytes;
            entry.photoType = type;
            return this;
        }

        Builder publication(long version, Instant time) {
            entry.eventVersion = version;
            entry.publishedAt = time;
            return this;
        }

        DiaryEntry build() {
            return entry;
        }
    }

    Long minutes() {
        return arrivalTime == null || catchTime == null
                ? null
                : Duration.between(arrivalTime, catchTime).toMinutes();
    }

    DiaryView view() {
        return new DiaryView(
                id,
                lakeId,
                species,
                caughtDate,
                bait,
                released,
                nickname,
                weight,
                arrivalTime,
                catchTime,
                notes,
                publicEntry,
                minutes(),
                photo != null);
    }

    PublicCatch publicView() {
        return new PublicCatch(
                id,
                owner,
                lakeId,
                species,
                caughtDate,
                bait,
                released,
                nickname,
                weight,
                minutes(),
                photo != null,
                publishedAt);
    }
}
