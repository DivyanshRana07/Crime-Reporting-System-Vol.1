package Citizens; // Ensure this matches your package structure

import CrimeReports.CrimeReports;
import PoliceOfficers.PoliceOfficer;
import Admins.Admin;
import java.util.Scanner;

public class CrimeReportingSystem {

    private static final int MAX_CITIZENS = 100; // Define a max capacity for citizens
    private static Citizen[] citizens = new Citizen[MAX_CITIZENS];
    private static int citizenCount; // Tracks the number of registered citizens

    public static void main(String[] args) {
        CitizenFunctionalities cf = new CitizenFunctionalities();
        citizenCount = cf.loadCitizensFromFile(citizens); // Load existing citizens at startup
        Scanner sc = new Scanner(System.in);

        boolean running = true;
        while (running) {
            System.out.println("\n==================== Welcome to Crime Reporting System!!! ====================");
            System.out.println("=================== Enter your choice based on Who you are ===================\n");
            System.out.println("1. Citizen \n2. Police Officer \n3. Admin \n4. Exit");
            System.out.print("Your Choice : ");
            int n = -1; // Initialize with an invalid choice
            try {
                n = sc.nextInt();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine(); // Consume the invalid input
                continue; // Restart the loop
            }
            sc.nextLine(); // Consume newline after reading int

            switch (n) {
                case 1:
                    runCitizenPortal(sc, cf);
                    break;
                case 2:
                    runPolicePortal(sc);
                    break;
                case 3:
                    runAdminPortal(sc);
                    break;
                case 4:
                    System.out.println("Exiting the System!");
                    running = false;
                    break;
                default:
                    System.out.println("Enter a valid Choice!!");
                    break;
            }
        }
        sc.close(); // Close the scanner when the application exits
    }

    private static void runCitizenPortal(Scanner sc, CitizenFunctionalities cf) {
        System.out.println("\n==================== Citizen Portal ====================");
        System.out.println("1. Login (Already Registered) \n2. Register (New User) \n3. Go Back");
        System.out.print("Your Choice : ");
        int m = -1;
        try {
            m = sc.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            sc.nextLine();
            return; // Go back to main menu
        }
        sc.nextLine(); // Consume newline

        String adhaarID = null;
        boolean proceedToDashboard = false;
        Citizen currentCitizen = null; // Track the logged-in or newly registered citizen

        switch (m) {
            case 1: // Login
                boolean loginSuccess = false;
                while (!loginSuccess) {
                    System.out.println("\nEnter 0 to go back.");
                    // Allow "0" to exit login
                    adhaarID = InputValidator.getValidatedId(sc, "Enter your 12-digit Aadhaar ID: ", true);
                    if (adhaarID.equals("0")) break; // Exit login loop

                    String pass = InputValidator.getValidatedPassword(sc, "Enter Password: "); // Use validated password
                    if (pass.equals("0") && InputValidator.getValidatedId(sc, "", true).equals("0")) break; // Check if 0 was for exit (hacky, ideally separate password exit)

                    if (cf.citizenLogin(adhaarID, pass)) {
                        currentCitizen = cf.findCitizenByAdhaar(adhaarID, citizens, citizenCount);
                        loginSuccess = true;
                        System.out.println("Welcome to your citizen dashboard!\n");
                        proceedToDashboard = true;
                    } else {
                        System.out.println("--> Login failed. Please try again.\n");
                    }
                }
                break;
            case 2: // Register
                // Citizen.registerCitizen now handles all validation and saving
                currentCitizen = Citizen.registerCitizen(sc);
                if (currentCitizen != null) { // If registration was successful (not cancelled by '0')
                    // Add new citizen to array if there's space
                    if (citizenCount < MAX_CITIZENS) {
                        citizens[citizenCount] = currentCitizen;
                        citizenCount++;
                        proceedToDashboard = true;
                        adhaarID = currentCitizen.getAdhaarID(); // Get the new Adhaar ID
                    } else {
                        System.out.println("System full, cannot register more citizens.");
                    }
                }
                break;
            case 3: // Go Back
                return; // Return to main menu
            default:
                System.out.println("Invalid choice.");
                break;
        }

        if (proceedToDashboard && currentCitizen != null) {
            citizenDashboard(sc, cf, currentCitizen); // Pass the Citizen object directly
        }
    }

    private static void citizenDashboard(Scanner sc, CitizenFunctionalities cf, Citizen currentCitizen) {
        boolean loggedIn = true;
        while(loggedIn) {
            System.out.println("\n==================== Citizen Dashboard ====================");
            System.out.println("1. Report New Case \n2. View My Reported Cases \n3. Logout");
            System.out.print("Your Choice : ");
            int r = -1;
            try {
                r = sc.nextInt();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
                continue;
            }
            sc.nextLine(); // Consume newline

            switch (r) {
                case 1:
                    reportNewCase(sc, cf, currentCitizen); // Pass currentCitizen object
                    break;
                case 2:
                    cf.viewReport(currentCitizen);
                    break;
                case 3:
                    System.out.println("Logging Out...");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Enter a valid input!!");
                    break;
            }
        }
    }

    private static void reportNewCase(Scanner sc, CitizenFunctionalities cf, Citizen reporter) {
        System.out.println("\n--- New Crime Report ---");

        String crimeType = InputValidator.getValidatedString(sc, "Enter the type of crime (e.g., Robbery): ");
        System.out.print("Enter a short description of Crime: ");
        String description = sc.nextLine(); // Description can be anything, no strict validation
        String location = InputValidator.getValidatedString(sc, "Enter crime location (City/Area): ");
        String date = InputValidator.getValidatedDate(sc, "When did it happen");

        System.out.print("How many suspects do you have? (Enter 0 if none): ");
        int numSuspects = 0;
        try {
            numSuspects = sc.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        sc.nextLine(); // Consume newline

        Suspect[] sus;
        if (numSuspects <= 0) {
            sus = new Suspect[]{new Suspect("NA", "NA", "NA")};
        } else {
            sus = new Suspect[numSuspects];
            for (int i = 0; i < numSuspects; i++) {
                System.out.println("--- Suspect " + (i + 1) + " ---");
                String name = InputValidator.getValidatedString(sc, "Enter name: ");
                String contact = InputValidator.getValidatedPhoneNumber(sc, "Enter 10-digit contact (or 0 to skip): ");
                if(contact.equals("0")) contact = "NA"; // If user typed 0 to skip
                String address = InputValidator.getValidatedString(sc, "Enter address: "); // Using validated string for address
                sus[i] = new Suspect(name, contact, address);
            }
        }

        System.out.print("How many Victims are there?: ");
        int numVictims = 0;
        try {
            numVictims = sc.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        sc.nextLine(); // Consume newline

        Victim[] vic;
        if (numVictims <= 0) { // Even if 0 victims, initialize with NA for consistency
            vic = new Victim[]{new Victim("NA", "NA", "NA")};
        } else {
            vic = new Victim[numVictims];
            for (int i = 0; i < numVictims; i++) {
                System.out.println("--- Victim " + (i + 1) + " ---");
                String name = InputValidator.getValidatedString(sc, "Enter name: ");
                String contact = InputValidator.getValidatedPhoneNumber(sc, "Enter 10-digit contact (or 0 to skip): ");
                if(contact.equals("0")) contact = "NA"; // If user typed 0 to skip
                String address = InputValidator.getValidatedString(sc, "Enter address: "); // Using validated string for address
                vic[i] = new Victim(name, contact, address);
            }
        }


        System.out.print("How many witnesses are there? (Enter 0 if none): ");
        int numWitnesses = 0;
        try {
            numWitnesses = sc.nextInt();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
        sc.nextLine(); // Consume newline

        Witness[] wit;
        if (numWitnesses <= 0) {
            wit = new Witness[]{new Witness("NA", "NA", "NA")};
        } else {
            wit = new Witness[numWitnesses];
            for (int i = 0; i < numWitnesses; i++) {
                System.out.println("--- Witness " + (i + 1) + " ---");
                String name = InputValidator.getValidatedString(sc, "Enter name: ");
                String contact = InputValidator.getValidatedPhoneNumber(sc, "Enter 10-digit contact (or 0 to skip): ");
                if(contact.equals("0")) contact = "NA"; // If user typed 0 to skip
                String address = InputValidator.getValidatedString(sc, "Enter address: "); // Using validated string for address
                wit[i] = new Witness(name, contact, address);
            }
        }

        CrimeReports cr = new CrimeReports(reporter.getAdhaarID(), crimeType, description, location, date, sus, vic, wit);
        // The reporter object is already known and passed to this method
        reporter.reportCrime(cr);
    }

    private static void runPolicePortal(Scanner sc) {
        PoliceOfficer loggedOfficer = null;
        while (loggedOfficer == null) {
            System.out.println("\n================== Officer Login ====================");
            System.out.println("Enter 0 to go back.");
            // Allow "0" to exit login
            String officerID = InputValidator.getValidatedId(sc, "Enter your 12-digit Officer ID: ", true);
            if (officerID.equals("0")) break;

            String officerPass = InputValidator.getValidatedPassword(sc, "Enter Password: "); // Use validated password
            if (officerPass.equals("0") && InputValidator.getValidatedId(sc, "", true).equals("0")) break; // Check if 0 was for exit (hacky)

            loggedOfficer = PoliceOfficer.login(officerID, officerPass);
            if (loggedOfficer == null) {
                System.out.println("--> Login failed. Please try again.\n");
            }
        }
        if (loggedOfficer != null) {
            boolean officerLoggedIn = true;
            while (officerLoggedIn) {
                System.out.println("\n================ Welcome to Officer Dashboard! ================");
                System.out.println("1. View Assigned Cases \n2. Update Case Status \n3. Logout");
                System.out.print("Enter your choice: ");
                int c = -1;
                try {
                    c = sc.nextInt();
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    sc.nextLine();
                    continue;
                }
                sc.nextLine(); // Consume newline

                switch (c) {
                    case 1:
                        loggedOfficer.viewAssignedCases();
                        break;
                    case 2:
                        System.out.print("Enter CaseID to update: ");
                        String caseID = sc.nextLine(); // Case ID is typically just numbers, but can be a string
                        System.out.print("Enter new status for the case (e.g., Pending, Investigating, Resolved, Completed): ");
                        String caseStatus = sc.nextLine(); // Status can be free text, might need specific validation later
                        loggedOfficer.updateCaseStatus(caseID, caseStatus);
                        break;
                    case 3:
                        System.out.println("Logging You Out!!");
                        officerLoggedIn = false;
                        break;
                    default:
                        System.out.println("Enter a valid choice!!!");
                        break;
                }
            }
        }
    }

    private static void runAdminPortal(Scanner sc) {
        Admin currentAdmin = null;
        while (currentAdmin == null) {
            System.out.println("\n================== Admin Login ==================");
            System.out.println("Enter 0 to go back.");
            // Allow "0" to exit login
            String adminID = InputValidator.getValidatedId(sc, "Enter your 12-digit Admin ID: ", true);
            if (adminID.equals("0")) break;

            String adminPass = InputValidator.getValidatedPassword(sc, "Enter Password: "); // Use validated password
            if (adminPass.equals("0") && InputValidator.getValidatedId(sc, "", true).equals("0")) break; // Check if 0 was for exit (hacky)

            currentAdmin = Admin.login(adminID, adminPass);
            if (currentAdmin == null) {
                System.out.println("--> Login failed. Please try again.\n");
            }
        }
        if (currentAdmin != null) {
            boolean adminLoggedIn = true;
            while (adminLoggedIn) {
                System.out.println("\n=================== Welcome to Admin Dashboard! ====================");
                System.out.println("1. View All Officers");
                System.out.println("2. View All Crime Reports");
                System.out.println("3. Assign Case to Officer");
                System.out.println("4. Clear Completed Cases");
                System.out.println("5. Logout");
                System.out.print("Enter choice: ");
                int choice = -1;
                try {
                    choice = sc.nextInt();
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    sc.nextLine();
                    continue;
                }
                sc.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        currentAdmin.viewAllOfficers();
                        break;
                    case 2:
                        currentAdmin.viewAllCrimeReports();
                        break;
                    case 3:
                        System.out.print("Enter Case ID to assign: ");
                        String caseID = sc.nextLine();
                        // Admin assigning an officer, so "0" should not be a valid officer ID
                        String officerAdhaar = InputValidator.getValidatedId(sc, "Enter 12-digit Officer Adhaar ID to assign to: ", false);
                        currentAdmin.assignCase(caseID, officerAdhaar);
                        break;
                    case 4:
                        currentAdmin.clearCompletedCases();
                        break;
                    case 5:
                        System.out.println("Logging out from Admin portal...");
                        adminLoggedIn = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                        break;
                }
            }
        }
    }
}