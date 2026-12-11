# SmartRescue 2027
Smart City Emergency Response System (SCERS), implemented in Java with a GUI.
Part 2 of the Software Architecture module project.

## Project Structure (3 tier architecture)
| Folder/Package   | Tier          | Contents                                                                                                                                                                              |
|------------------|---------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `src/gui`        | Presentation  | `MainFrame`, abstract `BasePanel`, `ReporterPanel`, `OperatorDashboard`, `AmbulanceTeamPanel`, `HospitalPortalPanel`                                                                  |
| `src/logic`      | Logic         | `EmergencyManager`, `AmbulanceDispatcher`, `HospitalSelector`, `TransferService`                                                                                                      |
| `src/user`       | Logic         | abstract `User`, `EmergencyOperator`, `AmbulanceTeam`, `HospitalStaff`                                                                                                                |
| `src/model`      | Logic         | `Emergency`, `Location`, `Patient`, `EmergencyReporter`, `Ambulance`, `Hospital`, `HospitalTransfer`. All enums: `EmergencyStatus`, `Severity`, `MedicalSpecialty`, `AmbulanceStatus` |
| `src/repository` | Data          | generic abstract `Repository<T>` and `EmergencyRepository`, `PatientRepository`, `AmbulanceRepository`, `HospitalRepository`, `TransferRepository`                                    |
| `src/exception`  | All Tiers     | `SCERSException`                                                                                                                                                                      |
| `src/Main.java`  | Main Run      | loads the data, builds the logic tier and runs the whole system                                                                                                                       |
| `data/`          | Data files    | `ambulances.csv`, `hospitals.csv`, `emergencies.csv`, `patients.csv`, `transfers.csv`                                                                                                 |

## Using The System
The home screen has one entry point per actor:

- **Report an emergency (Emergency Reporter):** enter the location, type, severity, number of injured people and a description.
- **Operator Dashboard (Emergency Operator):** view and filter emergencies, Verify a reported emergency, Assign ambulance to a verified one, View details, and Close a resolved emergency.
- **Ambulance Team App (choose the crew of an ambulance):** update the status to Responding and On scene, Update patient details and required specialty, Find hospitals, Transfer the patients to the selected hospital, then Resolve.
- **Hospital Portal (choose a hospital):** update available beds, emergency capacity and medical specialties information for the chosen hospital.

The emergency status can only move forward in the following order: Reported - Verified - Responding - On Scene - Resolved - Closed.
**Actions in the wrong order are rejected with a message**.

## Data Files
All data is saved to the CSV files in the `data/` folder after every change and loaded again
when the program starts.

- `ambulances.csv` and `hospitals.csv` contain the sample ambulances and hospitals data.
- `emergencies.csv`, `patients.csv` and `transfers.csv` start with only the column header line and are filled by the program.
- Hospital specialties are separated by `;`, for example `TRAUMA;GENERAL` because there can be more than one speciality in one data column.