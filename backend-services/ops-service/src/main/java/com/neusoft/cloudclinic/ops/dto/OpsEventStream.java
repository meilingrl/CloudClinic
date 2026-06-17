package com.neusoft.cloudclinic.ops.dto;

public enum OpsEventStream {
    OUTBOX("outbox", "ops.outbox.read"),
    INBOX("inbox", "ops.inbox.read"),
    DEAD_LETTER("dead-letters", "ops.dead-letter.read");

    private final String pathSegment;
    private final String readScope;

    OpsEventStream(String pathSegment, String readScope) {
        this.pathSegment = pathSegment;
        this.readScope = readScope;
    }

    public String pathSegment() {
        return pathSegment;
    }

    public String readScope() {
        return readScope;
    }
}
