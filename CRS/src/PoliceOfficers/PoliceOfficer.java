package PoliceOfficers;

import User.User;
import CrimeReports.ReportsManager; // <-- IMPORT THE NEW CLASS
import java.io.*;
import java.util.Scanner;

public class PoliceOfficer extends User {
    private String adhaarID;
    private String name;
    private String password;

    private static final String OFFICER_FILE = "officers.txt";
    private static final String CRIME_REPORT_FILE = "Crime_Reports.txt";

    public PoliceOfficer(String adhaarID, String name, String contactNumber, String email, String address, String DOB, String password) {
        super(adhaarID, name, password);
        this.adhaarID = adhaarID;
        this.name = name;
        this.password = password;
    }

    public static PoliceOfficer login(String adhaarID, String password) {
        // ... login logic remains the same
        try (BufferedReader reader = new BufferedReader(new FileReader(OFFICER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 7 && data[0].trim().equals(adhaarID.trim()) && data[6].trim().equals(password.trim())) {
                    System.out.println("Logged in Successfully!!");
                    return new PoliceOfficer(data[0], data[1], data[2], data[3], data[4], data[5], data[6]);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading officer file: " + e.getMessage());
        }
        return null;
    }

    public void viewAssignedCases() {
        System.out.println("\n--- Summary of Your Assigned Cases ---");

        // FIX: Call the method from the correct ReportManager class
        ReportsManager.viewCrimeReportsSummary(CRIME_REPORT_FILE, this.adhaarID);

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

    public void updateCaseStatus(String caseID, String newStatus) {
        // ... updateCaseStatus logic remains the same
        File inputFile = new File(CRIME_REPORT_FILE);
        File tempFile = new File("temp_crime_reports.txt");
        boolean caseFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                String[] data = currentLine.split("\\|~\\|");
                String currentCaseID = data[1].split("=")[1];
                String officerID = data[9].split("=")[1];

                if (currentCaseID.equals(caseID) && officerID.equals(this.adhaarID)) {
                    data[10] = "Status=" + newStatus;
                    writer.write(String.join("|~|", data) + System.lineSeparator());
                    caseFound = true;
                } else {
                    writer.write(currentLine + System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.out.println("Error updating case status: " + e.getMessage());
            return;
        }

        if (caseFound) {
            if (inputFile.delete()) {
                tempFile.renameTo(inputFile);
            }
            System.out.println("Case " + caseID + " status updated successfully.");
        } else {
            tempFile.delete();
            System.out.println("Case ID " + caseID + " not found or not assigned to you.");
        }
    }
}