package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.PublicCatch;

import jakarta.persistence.*;

import java.time.*;

@Entity
@Table(name = "community_posts")
class CommunityPost {
    @Id String id;
    long eventVersion;
    boolean active;
    String username, lakeId, species, bait, nickname;
    LocalDate caughtDate;
    boolean released, hasPhoto;
    Double weight;
    Long minutes;
    Instant publishedAt;

    protected CommunityPost() {}

    CommunityPost(String id) {
        this.id = id;
    }

    void apply(long version, PublicCatch p) {
        eventVersion = version;
        active = p != null;
        if (p == null) {
            username = lakeId = species = bait = nickname = null;
            caughtDate = null;
            released = hasPhoto = false;
            weight = null;
            minutes = null;
            publishedAt = null;
            return;
        }
        username = p.username();
        lakeId = p.lakeId();
        species = p.species();
        bait = p.bait();
        nickname = p.nickname();
        caughtDate = p.caughtDate();
        released = p.released();
        hasPhoto = p.hasPhoto();
        weight = p.weight();
        minutes = p.minutes();
        publishedAt = p.publishedAt();
    }

    PublicCatch view() {
        return new PublicCatch(
                id,
                username,
                lakeId,
                species,
                caughtDate,
                bait,
                released,
                nickname,
                weight,
                minutes,
                hasPhoto,
                publishedAt);
    }
}
