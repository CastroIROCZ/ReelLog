package edu.cpp.reellog.contracts;

public final class Broker {
    private Broker() {}

    public static final String EXCHANGE = "reellog.catches",
            QUEUE = "reellog.community",
            KEY = "catch.changed",
            DEAD = "reellog.community.dead";
}
