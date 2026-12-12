package edu.cpp.reellog.contracts;

public record CatchEvent(String id, long version, PublicCatch post) {
    public boolean withdrawn() {
        return post == null;
    }
}
