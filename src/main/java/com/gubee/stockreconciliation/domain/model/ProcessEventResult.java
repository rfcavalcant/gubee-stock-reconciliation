package com.gubee.stockreconciliation.domain.model;

public record ProcessEventResult(
        ProcessingStatus status,
        String message
) {

    public static ProcessEventResult processed(String message) {
        return new ProcessEventResult(ProcessingStatus.PROCESSED, message);
    }

    public static ProcessEventResult ignored(String message) {
        return new ProcessEventResult(ProcessingStatus.IGNORED, message);
    }

    public static ProcessEventResult pending(String message) {
        return new ProcessEventResult(ProcessingStatus.PENDING, message);
    }

    public static ProcessEventResult inconsistent(String message) {
        return new ProcessEventResult(ProcessingStatus.INCONSISTENT, message);
    }
}
