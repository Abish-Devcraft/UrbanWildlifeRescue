
package model;

public enum IncidentStatus {

    REPORTED,
    PENDING_ASSIGNMENT,
    ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public static IncidentStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Incident status cannot be empty.");
        }

        String normalised = value.trim()
                .replace(" ", "_")
                .toUpperCase();

        return IncidentStatus.valueOf(normalised);
    }

    public String getDisplayName() {
        return name().replace("_", " ");
    }
}
