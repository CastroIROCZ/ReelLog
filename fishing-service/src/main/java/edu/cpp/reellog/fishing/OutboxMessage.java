package edu.cpp.reellog.fishing;

import jakarta.persistence.*;

@Entity
@Table(name = "catch_outbox")
class OutboxMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Lob
    @Column(nullable = false)
    String payload;

    protected OutboxMessage() {}

    OutboxMessage(String payload) {
        this.payload = payload;
    }
}
