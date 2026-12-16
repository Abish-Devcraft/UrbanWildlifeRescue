
package model;

public enum TeamStatus {

    AVAILABLE,
    ASSIGNED,
    UNAVAILABLE;

    public static TeamStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Team status cannot be empty.");
        }

        return TeamStatus.valueOf(
                value.trim().replace(" ", "_").toUpperCase()
        );
    }

    public String getDisplayName() {
        return name().replace("_", " ");
    }
}
