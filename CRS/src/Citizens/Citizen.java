package Citizens;
import CrimeReports.CrimeReports;
import java.io.*;
import java.util.Scanner;

public class Citizen {
    private String adhaarID;
    private String name;
    private String address;
    private String DOB;
    private String password;
    private String contactNumber;
    private boolean hasReportedCrime;
    private String email; // Added email field

    private static final String CITIZEN_FILE = "Citizen_details.txt";

    // Constructor updated to include email
    public Citizen(String adhaarID, String name, String contactNumber, String email, String address, String DOB, String password, boolean hasReportedCrime) {
        this.adhaarID = adhaarID;
        this.name = name;
        this.contactNumber = contactNumber;
        this.email = email; // Initialize email
        this.address = address;
        this.DOB = DOB;
        this.password = password;
        this.hasReportedCrime = hasReportedCrime;
    }

    // Getters (AdhaarID, Name, Password, etc.) remain as before
    public String getAdhaarID() {
        return adhaarID;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getDOB() {
        return DOB;
    }

    public boolean getHasReportedCrime() {
        return hasReportedCrime;
    }

    public void setHasReportedCrime(boolean hasReportedCrime) {
        this.hasReportedCrime = hasReportedCrime;
    }

    public void reportCrime(CrimeReports cr) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("Crime_Reports.txt", true))) {
            w.write(cr.toString());
            w.newLine();
            // FIX: This parsing logic now correctly matches the CrimeReports.toString() format
            String caseId = cr.toString().split("\\|~\\|")[1].split("=")[1];
            System.out.println("--> Case Successfully Reported! Your Case ID is: " + caseId);
        } catch (IOException e) {
            System.out.println("--> An error occurred while reporting the crime. Please try again.");
            System.out.println("Error details: " + e.getMessage());
        }
    }

    public static Citizen registerCitizen(Scanner sc) {
        System.out.println("\n============== Registration Initiated ==============");
        String adhaarID;
        while (true) {
            // Crucial change: allowExit = false for registration ID
            adhaarID = InputValidator.getValidatedId(sc, "Enter your 12-digit Adhaar Number: ", false);
            if (isAdhaarIDUnique(adhaarID)) {
                break;
            } else {
                System.out.println("--> This Adhaar ID is already registered. Please login or use a different ID.");
            }
        }

        String name = InputValidator.getValidatedString(sc, "Enter your full name: ");
        String contactNumber = InputValidator.getValidatedPhoneNumber(sc, "Enter your 10-digit contact number: ");
        String email = InputValidator.getValidatedEmail(sc, "Enter your email address: ");
        String address = InputValidator.getValidatedString(sc, "Enter your address: ");
        String DOB = InputValidator.getValidatedDate(sc, "Enter your Date of Birth");
        String password = InputValidator.getValidatedPassword(sc, "Create a password");

        Citizen newCitizen = new Citizen(adhaarID, name, contactNumber, email, address, DOB, password, false);
        saveCitizen(newCitizen);
        System.out.println("--> Registration Successful!");
        return newCitizen;
    }

    private static boolean isAdhaarIDUnique(String adhaarID) {
        try (BufferedReader reader = new BufferedReader(new FileReader(CITIZEN_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 0 && data[0].equals(adhaarID)) {
                    return false; // Adhaar ID already exists
                }
            }
        } catch (IOException e) {
            // File might not exist yet, which means all IDs are unique
            return true;
        }
        return true; // Adhaar ID is unique
    }

    public static void saveCitizen(Citizen citizen) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CITIZEN_FILE, true))) {
            // Updated to include email
            writer.write(String.join(",",
                    citizen.getAdhaarID(),
                    citizen.getPassword(),
                    citizen.getName(),
                    citizen.getContactNumber(),
                    citizen.getEmail(), // Added email
                    citizen.getAddress(),
                    citizen.getDOB(),
                    String.valueOf(citizen.getHasReportedCrime())
            ));
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving citizen to file: " + e.getMessage());
        }
    }
}