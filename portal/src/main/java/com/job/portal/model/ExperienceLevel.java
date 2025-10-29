package com.job.portal.model;

import lombok.Getter;

@Getter
public enum ExperienceLevel {
    ENTRY_LEVEL("Entry Level"),
    JUNIOR("Junior"),
    MID_LEVEL("Mid Level"),
    SENIOR("Senior"),
    LEAD("Lead"),
    MANAGER("Manager"),
    EXECUTIVE("Executive");

    private final String displayName;

    ExperienceLevel(String displayName) {
        this.displayName = displayName;
    }

}
