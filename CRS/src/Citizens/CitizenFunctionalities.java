package Citizens;
import CrimeReports.CrimeReports;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
//import .CrimeReports; // Import CrimeReports
import PoliceOfficers.PoliceOfficer; // Assuming PoliceOfficer is needed here for loading/viewing related data

public class CitizenFunctionalities {

    private static final String CITIZEN_FILE = "Citizen_details.txt";
    private static final String CRIME_REPORTS_FILE = "Crime_Reports.txt"; // Added for saving crime reports

    public int loadCitizensFromFile(Citizen[] citizens) {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(CITIZEN_FILE))) {
            String line;
            while ((line = reader.readLine()) != null && count < citizens.length) {
                String[] data = line.split(",");
                // Ensure enough data fields are present (now 8 including email)
                if (data.length >= 8) {
                    String adhaarID = data[0];
                    String password = data[1];
                    String name = data[2];
                    String contactNumber = data[3];
                    String email = data[4]; // New email field
                    String address = data[5];
                    String dob = data[6];
                    boolean hasReportedCrime = Boolean.parseBoolean(data[7]);
                    citizens[count] = new Citizen(adhaarID, name, contactNumber, email, address, dob, password, hasReportedCrime);
                    count++;
                } else {
                    System.out.println("Skipping malformed citizen record: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("No existing citizen data found or error loading: " + e.getMessage());
        }
        return count;
    }

    public boolean citizenLogin(String adhaarID, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(CITIZEN_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Ensure enough data fields for login (Adhaar ID and Password)
                if (data.length >= 2 && data[0].equals(adhaarID) && data[1].equals(password)) {
                    return true; // Login successful
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading citizen data for login: " + e.getMessage());
        }
        return false; // Login failed
    }

    // New method to report and save a crime
    public void reportNewCrime(CrimeReports cr) {
        CrimeReports.saveCrimeReport(cr); // Delegate saving to CrimeReports static method
        System.out.println("Crime Report Filed Successfully! Case ID: " + cr.getCaseID());
        // Optionally, update the citizen's hasReportedCrime status here if needed
        // This would require finding the citizen in the `citizens` array and updating the file.
    }

    // Find citizen by Adhaar ID
    public Citizen findCitizenByAdhaar(String adhaarID, Citizen[] citizens, int citizenCount) {
        for (int i = 0; i < citizenCount; i++) {
            if (citizens[i] != null && citizens[i].getAdhaarID().equals(adhaarID)) {
                return citizens[i];
            }
        }
        return null;
    }

    // View reports for a specific citizen
    public void viewReport(Citizen currentLoggedUser) {
        System.out.println("\n--- Summary of My Crime Reports ---");
        System.out.println("+------------+--------------------+--------------------+------------+------------------+");
        System.out.println("| CASE ID    | CRIME TYPE         | LOCATION           | STATUS     | ASSIGNED TO      |");
        System.out.println("+------------+--------------------+--------------------+------------+------------------+");

        List<CrimeReports> userReports = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(CRIME_REPORTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                CrimeReports report = CrimeReports.parseCrimeReport(line); // Use static parser
                if (report != null && report.getReporterID().equals(currentLoggedUser.getAdhaarID())) {
                    userReports.add(report);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading crime reports: " + e.getMessage());
        }

        if (userReports.isEmpty()) {
            System.out.println("| No reports found for this citizen.                                       |");
        } else {
            for (CrimeReports report : userReports) {
                System.out.printf("| %-10s | %-18s | %-18s | %-10s | %-16s |\n",
                        report.getCaseID(),
                        report.getCrimeType(),
                        report.getLocation(),
                        report.getStatus(),
                        report.getAssignedOfficerID().equals("NA") ? "Not Assigned" : report.getAssignedOfficerID());
            }
        }
        System.out.println("+------------+--------------------+--------------------+------------+------------------+");

        // Option to view full details
        while (true) {
            System.out.println("\n--> Enter a Case ID to view full A-Z details, or enter 0 to go back.");
            System.out.print("Enter Case ID: ");
            String caseID = new Scanner(System.in).nextLine(); // Using a new scanner for single input

            if (caseID.equals("0")) {
                break; // Go back to dashboard
            }

            CrimeReports selectedReport = null;
            for (CrimeReports report : userReports) {
                if (report.getCaseID().equals(caseID)) {
                    selectedReport = report;
                    break;
                }
            }

            if (selectedReport != null) {
                selectedReport.displayFullDetails(); // Assuming CrimeReports has this method
            } else {
                System.out.println("--> No case found with ID: " + caseID);
            }
        }
    }

    // Method to update citizen's hasReportedCrime status in the file (if necessary)
    public void updateCitizenReportStatus(String adhaarID, boolean newStatus) {
        File inputFile = new File(CITIZEN_FILE);
        File tempFile = new File("Citizen_details_temp.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                String[] data = currentLine.split(",");
                if (data.length >= 8 && data[0].equals(adhaarID)) {
                    // Update the hasReportedCrime status
                    data[7] = String.valueOf(newStatus);
                    writer.write(String.join(",", data));
                } else {
                    writer.write(currentLine);
                }
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error updating citizen report status: " + e.getMessage());
            return;
        }

        if (!inputFile.delete()) {
            System.out.println("Could not delete original citizen file.");
            return;
        }
        if (!tempFile.renameTo(inputFile)) {
            System.out.println("Could not rename temp citizen file.");
        }
    }
}