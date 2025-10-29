package com.job.portal.model;

import lombok.Getter;

@Getter
public enum NotificationFrequency {
    INSTANT("Instant"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    NEVER("Never");

    private final String displayName;

    NotificationFrequency(String displayName) {
        this.displayName = displayName;
    }

}
