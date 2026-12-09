package model;

/* A member of the public that reports an incident or an emergency */
public class EmergencyReporter {
    private String name;
    private String phone;

    public EmergencyReporter(String name, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Reporter name should not be empty");
        }
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }
    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}
