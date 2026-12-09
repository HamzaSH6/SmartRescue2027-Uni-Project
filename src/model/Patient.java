package model;

/* Patient is the Injured Person at an Emergency */
public class Patient {
    private String patientID;
    private String incidentID;
    private String name;
    private int age;
    private String condition;
    private MedicalSpecialty requiredSpecialty;

    /* Used if patient details are not known yet */
    public Patient(String patientID, String incidentID) {
        this(patientID, incidentID, "Unknown", 0, "Not assessed", MedicalSpecialty.GENERAL);
    }

    public Patient(String patientID, String incidentID, String name, int age, String condition, MedicalSpecialty requiredSpecialty) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        this.patientID = patientID;
        this.incidentID = incidentID;
        this.name = name;
        this.age = age;
        this.condition = condition;
        this.requiredSpecialty = requiredSpecialty;
    }

    public String getPatientID() {
        return patientID;
    }
    public String getIncidentID() {
        return incidentID;
    }
    public String getName() {
        return name;
    }
    public int getAge() {
        return age;
    }
    public String getCondition() {
        return condition;
    }
    public MedicalSpecialty getRequiredSpecialty() {
        return requiredSpecialty;
    }

    /* The Ambulance Team fills the details once they assess the patient on scene */
    public void updateDetails(String name, int age, String condition, MedicalSpecialty requiredSpecialty) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        this.name = name;
        this.age = age;
        this.condition = condition;
        this.requiredSpecialty = requiredSpecialty;
    }

    @Override
    public String toString() {
        return patientID + " - " + name + " (" + condition + ", needs " + requiredSpecialty + ")";
    }
}
