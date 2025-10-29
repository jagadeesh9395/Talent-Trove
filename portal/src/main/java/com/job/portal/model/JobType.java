package com.job.portal.model;

import lombok.Getter;

@Getter
public enum JobType {
    FULL_TIME("Full-time"),
    PART_TIME("Part-time"),
    CONTRACT("Contract"),
    TEMPORARY("Temporary"),
    INTERNSHIP("Internship"),
    FREELANCE("Freelance");

    private final String displayName;

    JobType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns an HTML-friendly string representation of the job type
     * @return HTML-safe string representation
     */
    public String toHtmlString() {
        return this.displayName;
    }

    /**
     * Converts a string to the corresponding JobType enum value
     * @param value the string value to convert
     * @return the corresponding JobType or null if not found
     */
    public static JobType fromString(String value) {
        if (value == null) {
            return null;
        }
        try {
            return JobType.valueOf(value.toUpperCase().replace("-", "_"));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
