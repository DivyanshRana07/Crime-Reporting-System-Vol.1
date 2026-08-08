package CrimeReports;

import Citizens.Suspect;
import Citizens.Victim;
import Citizens.Witness;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

public class CrimeReports {
    private String reporterID;
    private String caseID;
    private String crimeType;
    private String description;
    private String location;
    private String date;
    private Suspect[] suspects;
    private Victim[] victims;
    private Witness[] witnesses;
    private String assignedOfficerID;
    private String status;
    private int crimeSeverity;

    private static final String CRIME_REPORTS_FILE = "Crime_Reports.txt"; // File to store crime reports
    private static int nextCaseID = 1001; // Starting Case ID

    // Constructor
    public CrimeReports(String reporterID, String crimeType, String description, String location, String date,
                        Suspect[] suspects, Victim[] victims, Witness[] witnesses) {
        this.reporterID = reporterID;
        this.caseID = generateUniqueCaseID(); // Generate unique ID upon creation
        this.crimeType = crimeType;
        this.description = description;
        this.location = location;
        this.date = date;
        this.suspects = suspects;
        this.victims = victims;
        this.witnesses = witnesses;
        this.assignedOfficerID = "NA"; // Not Assigned by default
        this.status = "Pending"; // Pending by default
        this.crimeSeverity = 0; // Default severity
    }

    // Constructor for loading from file (includes CaseID, AssignedOfficerID, Status, Severity)
    public CrimeReports(String reporterID, String caseID, String crimeType, String description, String location, String date,
                        Suspect[] suspects, Victim[] victims, Witness[] witnesses, String assignedOfficerID, String status, int crimeSeverity) {
        this.reporterID = reporterID;
        this.caseID = caseID;
        this.crimeType = crimeType;
        this.description = description;
        this.location = location;
        this.date = date;
        this.suspects = suspects;
        this.victims = victims;
        this.witnesses = witnesses;
        this.assignedOfficerID = assignedOfficerID;
        this.status = status;
        this.crimeSeverity = crimeSeverity;
    }

    // Getters
    public String getReporterID() { return reporterID; }
    public String getCaseID() { return caseID; }
    public String getCrimeType() { return crimeType; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public Suspect[] getSuspects() { return suspects; }
    public Victim[] getVictims() { return victims; }
    public Witness[] getWitnesses() { return witnesses; }
    public String getAssignedOfficerID() { return assignedOfficerID; }
    public String getStatus() { return status; }
    public int getCrimeSeverity() { return crimeSeverity; }

    // Setters
    public void setAssignedOfficerID(String assignedOfficerID) { this.assignedOfficerID = assignedOfficerID; }
    public void setStatus(String status) { this.status = status; }
    public void setCrimeSeverity(int crimeSeverity) { this.crimeSeverity = crimeSeverity; }

    // --- Static methods for file operations ---

    private static String generateUniqueCaseID() {
        // Load the last used Case ID to ensure uniqueness across runs
        loadNextCaseID();
        return String.valueOf(nextCaseID++);
    }

    private static void loadNextCaseID() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CRIME_REPORTS_FILE))) {
            String line;
            int maxId = 1000; // Start searching from just before the default
            while ((line = reader.readLine()) != null) {
                // Example: ReporterID=...|~|CaseID=1001|~|CrimeType=...
                String[] parts = line.split("\\|~\\|");
                for (String part : parts) {
                    if (part.startsWith("CaseID=")) {
                        String idStr = part.substring("CaseID=".length());
                        try {
                            int currentId = Integer.parseInt(idStr);
                            if (currentId > maxId) {
                                maxId = currentId;
                            }
                        } catch (NumberFormatException e) {
                            // Ignore malformed Case IDs
                        }
                        break;
                    }
                }
            }
            nextCaseID = maxId + 1; // Set next ID to be one greater than the maximum found
        } catch (IOException e) {
            // File not found or other error, assume default starting ID
            nextCaseID = 1001;
        }
    }

    public static void saveCrimeReport(CrimeReports cr) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CRIME_REPORTS_FILE, true))) {
            writer.write("ReporterID=" + cr.getReporterID() + "|~|" +
                    "CaseID=" + cr.getCaseID() + "|~|" +
                    "CrimeType=" + cr.getCrimeType() + "|~|" +
                    "Description=" + cr.getDescription() + "|~|" +
                    "Location=" + cr.getLocation() + "|~|" +
                    "Date=" + cr.getDate() + "|~|" +
                    "Suspect=" + formatArrayForFile(cr.getSuspects()) + "|~|" +
                    "Victim=" + formatArrayForFile(cr.getVictims()) + "|~|" +
                    "Witness=" + formatArrayForFile(cr.getWitnesses()) + "|~|" +
                    "AssignedOfficerID=" + cr.getAssignedOfficerID() + "|~|" +
                    "Status=" + cr.getStatus() + "|~|" +
                    "CrimeSeverity=" + cr.getCrimeSeverity());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving crime report to file: " + e.getMessage());
        }
    }

    // Helper to format arrays of Suspect/Victim/Witness objects for file saving
    private static String formatArrayForFile(Object[] array) {
        if (array == null || array.length == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < array.length; i++) {
            sb.append(array[i].toString()); // Assumes toString() is overridden in Suspect/Victim/Witness
            if (i < array.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    // Helper to parse a single line from the file back into a CrimeReports object
    public static CrimeReports parseCrimeReport(String line) {
        String reporterID = "NA";
        String caseID = "NA";
        String crimeType = "NA";
        String description = "NA";
        String location = "NA";
        String date = "NA";
        Suspect[] suspects = new Suspect[]{new Suspect("NA", "NA", "NA")};
        Victim[] victims = new Victim[]{new Victim("NA", "NA", "NA")};
        Witness[] witnesses = new Witness[]{new Witness("NA", "NA", "NA")};
        String assignedOfficerID = "NA";
        String status = "NA";
        int crimeSeverity = 0;

        String[] parts = line.split("\\|~\\|");
        for (String part : parts) {
            if (part.startsWith("ReporterID=")) reporterID = part.substring("ReporterID=".length());
            else if (part.startsWith("CaseID=")) caseID = part.substring("CaseID=".length());
            else if (part.startsWith("CrimeType=")) crimeType = part.substring("CrimeType=".length());
            else if (part.startsWith("Description=")) description = part.substring("Description=".length());
            else if (part.startsWith("Location=")) location = part.substring("Location=".length());
            else if (part.startsWith("Date=")) date = part.substring("Date=".length());
            else if (part.startsWith("Suspect=")) suspects = parseArrayFromFile(part.substring("Suspect=".length()), Suspect.class);
            else if (part.startsWith("Victim=")) victims = parseArrayFromFile(part.substring("Victim=".length()), Victim.class);
            else if (part.startsWith("Witness=")) witnesses = parseArrayFromFile(part.substring("Witness=".length()), Witness.class);
            else if (part.startsWith("AssignedOfficerID=")) assignedOfficerID = part.substring("AssignedOfficerID=".length());
            else if (part.startsWith("Status=")) status = part.substring("Status=".length());
            else if (part.startsWith("CrimeSeverity=")) {
                try {
                    crimeSeverity = Integer.parseInt(part.substring("CrimeSeverity=".length()));
                } catch (NumberFormatException e) { /* default 0 */ }
            }
        }
        return new CrimeReports(reporterID, caseID, crimeType, description, location, date, suspects, victims, witnesses, assignedOfficerID, status, crimeSeverity);
    }


    // FIX: This toString() method now correctly uses the |~| delimiter
    @Override
    public String toString() {
        String suspectsStr = "Suspect=" + Arrays.toString(suspects);
        String victimsStr = "Victim=" + Arrays.toString(victims);
        String witnessesStr = "Witness=" + Arrays.toString(witnesses);

        return String.join("|~|",
                "ReporterID=" + reporterID,
                "CaseID=" + caseID,
                "CrimeType=" + crimeType,
                "Description=" + description,
                "Location=" + location,
                "Date=" + date,
                suspectsStr,
                victimsStr,
                witnessesStr,
                "AssignedOfficerID=" + assignedOfficerID,
                "Status=" + status,
                "CrimeSeverity=" + crimeSeverity
        );
    }

    // Helper to parse array strings from file (e.g., "[Suspect [name=NA], Suspect [name=John]]")
    private static <T> T[] parseArrayFromFile(String arrayString, Class<T> clazz) {
        if (arrayString.equals("[]") || arrayString.isEmpty()) {
            return (T[]) java.lang.reflect.Array.newInstance(clazz, 0); // Return empty array
        }
        // Remove leading/trailing brackets
        String content = arrayString.substring(1, arrayString.length() - 1);
        String[] objectStrings = content.split(", (?=\\w+\\s\\[)"); // Split by ", " but only if followed by "Word ["

        T[] result = (T[]) java.lang.reflect.Array.newInstance(clazz, objectStrings.length);
        for (int i = 0; i < objectStrings.length; i++) {
            String objStr = objectStrings[i].trim();
            // This part requires specific parsing logic for each class (Suspect, Victim, Witness)
            // For now, let's assume a simple structure or "NA" if parsing is complex.
            // A more robust solution would involve a static parse method in each of those classes.
            if (clazz == Suspect.class) {
                result[i] = (T) Suspect.parseFromString(objStr);
            } else if (clazz == Victim.class) {
                result[i] = (T) Victim.parseFromString(objStr);
            } else if (clazz == Witness.class) {
                result[i] = (T) Witness.parseFromString(objStr);
            }
        }
        return result;
    }


    // Method to display full details of a crime report
    public void displayFullDetails() {
        System.out.println("\n--- Full Crime Report Details (Case ID: " + caseID + ") ---");
        System.out.println("Reporter ID: " + reporterID);
        System.out.println("Crime Type: " + crimeType);
        System.out.println("Description: " + description);
        System.out.println("Location: " + location);
        System.out.println("Date: " + date);
        System.out.println("Status: " + status);
        System.out.println("Assigned Officer ID: " + (assignedOfficerID.equals("NA") ? "Not Assigned" : assignedOfficerID));
        System.out.println("Crime Severity: " + crimeSeverity);

        System.out.println("\n--- Suspects ---");
        if (suspects.length == 0 || (suspects.length == 1 && suspects[0].getName().equals("NA"))) {
            System.out.println("No suspects reported.");
        } else {
            for (Suspect s : suspects) {
                System.out.println("  Name: " + s.getName() + ", Contact: " + s.getContactNumber() + ", Address: " + s.getAddress());
            }
        }

        System.out.println("\n--- Victims ---");
        if (victims.length == 0 || (victims.length == 1 && victims[0].getName().equals("NA"))) {
            System.out.println("No victims reported.");
        } else {
            for (Victim v : victims) {
                System.out.println("  Name: " + v.getName() + ", Contact: " + v.getContactNumber() + ", Address: " + v.getAddress());
            }
        }

        System.out.println("\n--- Witnesses ---");
        if (witnesses.length == 0 || (witnesses.length == 1 && witnesses[0].getName().equals("NA"))) {
            System.out.println("No witnesses reported.");
        } else {
            for (Witness w : witnesses) {
                System.out.println("  Name: " + w.getName() + ", Contact: " + w.getContactNumber() + ", Address: " + w.getAddress());
            }
        }
        System.out.println("--------------------------------------------------");
    }
}