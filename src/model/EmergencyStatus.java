package model;

public enum EmergencyStatus {
    REPORTED,
    VERIFIED,
    RESPONDING,
    ON_SCENE,
    RESOLVED,
    CLOSED;

    public EmergencyStatus next() {
        int nextIndex = this.ordinal() + 1;
        if (nextIndex < values().length) {
            return values()[nextIndex];
        }
        return null;
    }

    public boolean canMoveTo(EmergencyStatus newStatus) {
        return newStatus != null && newStatus == next();
    }
}
