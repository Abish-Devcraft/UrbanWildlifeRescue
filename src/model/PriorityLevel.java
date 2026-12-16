
package model;

public enum PriorityLevel {

    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    NOT_ASSESSED;

    public static PriorityLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Priority cannot be empty.");
        }

        return PriorityLevel.valueOf(
                value.trim()
                        .replace(" ", "_")
                        .toUpperCase()
        );
    }

    public String getDisplayName() {
        return name().replace("_", " ");
    }
}
