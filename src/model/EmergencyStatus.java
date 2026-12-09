package model;

/* Stages of an Emergency in Order */
public enum EmergencyStatus {
    REPORTED,
    VERIFIED,
    RESPONDING,
    ON_SCENE,
    RESOLVED,
    CLOSED;

    /* Move to the Next Status and if last status then null */
    public EmergencyStatus next() {
        int nextIndex = this.ordinal() + 1;
        if (nextIndex < values().length) {
            return values()[nextIndex];
        }
        return null;
    }

    /* Ensures moving to the next status in the right order is True */
    public boolean canMoveTo(EmergencyStatus newStatus) {
        return newStatus != null && newStatus == next();
    }
}
