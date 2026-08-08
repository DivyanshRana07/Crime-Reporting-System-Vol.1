package Admins;

import User.User;
import CrimeReports.ReportsManager;
import java.io.*;
import java.util.Scanner;

public class Admin extends User {
    private String adminID;
    private String name;
    private String password;

    private static final String ADMIN_FILE = "admins.txt";
    private static final String OFFICER_FILE = "officers.txt";
    private static final String CRIME_REPORT_FILE = "Crime_Reports.txt";

    public Admin(String adminID, String name, String password) {
        super(adminID, name, password);
        this.adminID = adminID;
        this.name = name;
        this.password = password;
    }

    public static Admin login(String adminID, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader(ADMIN_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 3 && data[0].equals(adminID) && data[2].equals(password)) {
                    System.out.println("Logged in Successfully!!");
                    return new Admin(data[0], data[1], data[2]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading admin file: " + e.getMessage());
        }
        return null;
    }

    public void viewAllOfficers() {
        System.out.println("\n--- List of Registered Police Officers (A-Z Details) ---");
        String format = "| %-14s | %-20s | %-15s | %-20s | %-15s |%n";
        System.out.format("+----------------+----------------------+-----------------+----------------------+-----------------+%n");
        System.out.format(format, "ADHAAR ID", "NAME", "ADDRESS", "DOB", "CONTACT");
        System.out.format("+----------------+----------------------+-----------------+----------------------+-----------------+%n");
        try (BufferedReader reader = new BufferedReader(new FileReader(OFFICER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Ensure enough data fields are present before trying to access them
                if (data.length >= 6) { // AdhaarID, Name, Contact, Email, Address, DOB, Password (7 fields in officer.txt)
                    // indices: 0        1     2        3       4        5     6
                    System.out.format(format, data[0], data[1], data[4], data[5], data[2]); // Displaying contact(idx 2) and address(idx 4)
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading officers file: " + e.getMessage());
        }
        System.out.format("+----------------+----------------------+-----------------+----------------------+-----------------+%n");
    }

    public void viewAllCrimeReports() {
        System.out.println("\n--- Summary of All Crime Reports ---");
        // FIX: Call the method from the correct ReportManager class
        ReportsManager.viewCrimeReportsSummary(CRIME_REPORT_FILE, null); // null means show all reports

        System.out.println("\n--> Enter a Case ID to view full A-Z details, or enter 0 to go back.");
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("Enter Case ID: ");
            String choice = sc.nextLine();
            if (choice.equals("0")) {
                break;
            }
            // FIX: Call the method from the correct ReportManager class
            ReportsManager.viewFullCaseDetails(CRIME_REPORT_FILE, choice);
        }
    }

    // Unchanged methods (assignCase, clearCompletedCases) are the same as before
    public void assignCase(String caseID, String officerAdhaar) {
        File inputFile = new File(CRIME_REPORT_FILE);
        File tempFile = new File("temp_crime_reports.txt");
        boolean caseFound = false;
        boolean successfullyUpdated = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                String[] data = currentLine.split("\\|~\\|");
                // Ensure data array has enough elements before accessing
                if (data.length >= 10) { // Need at least index 9 for AssignedOfficerID
                    String currentCaseID = data[1].split("=")[1].trim(); // data[1] is "CaseID=XXXX"

                    if (currentCaseID.equals(caseID)) {
                        caseFound = true;
                        String currentOfficer = data[9].split("=")[1].trim(); // data[9] is "AssignedOfficerID=YYYY"

                        if (currentOfficer.equalsIgnoreCase("NA")) {
                            data[9] = "AssignedOfficerID=" + officerAdhaar;
                            writer.write(String.join("|~|", data) + System.lineSeparator());
                            successfullyUpdated = true;
                        } else {
                            writer.write(currentLine + System.lineSeparator());
                        }
                    } else {
                        writer.write(currentLine + System.lineSeparator());
                    }
                } else {
                    // Write malformed lines back to avoid data loss, or log an error
                    writer.write(currentLine + System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.out.println("Error processing assignment: " + e.getMessage());
            return;
        }

        if (!caseFound) {
            System.out.println("--> Error: Case ID " + caseID + " not found.");
            tempFile.delete(); // Delete temp file if no changes were made
        } else if (successfullyUpdated) {
            if (inputFile.delete()) {
                tempFile.renameTo(inputFile);
            } else {
                System.out.println("Error: Could not delete original crime reports file for update.");
                tempFile.delete(); // Clean up temp file
            }
            System.out.println("--> Case " + caseID + " assigned to officer " + officerAdhaar + " successfully.");
        } else {
            System.out.println("--> Case " + caseID + " is already assigned to an officer and cannot be reassigned.");
            tempFile.delete(); // Clean up temp file
        }
    }

    public void clearCompletedCases() {
        File inputFile = new File(CRIME_REPORT_FILE);
        File tempFile = new File("temp_crime_reports.txt");
        int completedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|~\\|");
                // Ensure data array has enough elements before accessing
                if (data.length >= 11) { // Need at least index 10 for Status
                    String status = data[10].split("=")[1].trim(); // data[10] is "Status=XXXX"
                    if (!status.equalsIgnoreCase("Completed") && !status.equalsIgnoreCase("Resolved")) {
                        writer.write(line + System.lineSeparator());
                    } else {
                        completedCount++;
                    }
                } else {
                    // If line is malformed, retain it to avoid data loss, or log an error
                    writer.write(line + System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.out.println("Error processing crime reports: " + e.getMessage());
            return;
        }

        if (inputFile.delete()) {
            if (tempFile.renameTo(inputFile)) {
                if (completedCount > 0) {
                    System.out.println("Cleared " + completedCount + " completed case(s) from records.");
                } else {
                    System.out.println("No completed or resolved cases found to clear.");
                }
            } else {
                System.out.println("Error: Could not rename temp crime reports file. Data might be in 'temp_crime_reports.txt'.");
            }
        } else {
            System.out.println("Error: Could not delete original crime reports file. Completed cases might still be present.");
            tempFile.delete(); // Ensure temp file is deleted if original couldn't be
        }
    }
}