package CrimeReports;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ReportsManager {

        /**
         * Displays a summary table of crime reports from a given file.
         * Can be filtered to show reports for a specific person (citizen or officer).
         * @param fileName The file to read reports from.
         * @param filterId If not null, only shows reports matching this reporter or officer ID.
         */
        public static void viewCrimeReportsSummary(String fileName, String filterId) {
            String format = "| %-8s | %-15s | %-20s | %-15s | %-15s |%n";
            System.out.format("+----------+-----------------+----------------------+-----------------+-----------------+%n");
            System.out.format(format, "CASE ID", "CRIME TYPE", "LOCATION", "STATUS", "ASSIGNED TO");
            System.out.format("+----------+-----------------+----------------------+-----------------+-----------------+%n");
            boolean reportsFound = false;

            try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\\|~\\|");

                    // Determine if the line should be shown
                    boolean show = (filterId == null) || // Show all if no filter is provided
                            (data[0].split("=")[1].trim().equals(filterId)) || // Or if the Reporter ID matches
                            (data.length > 9 && data[9].split("=")[1].trim().equals(filterId)); // Or if the Assigned Officer ID matches

                    if (data.length >= 11 && show) {
                        String caseId = data[1].split("=")[1].trim();
                        String crimeType = data[2].split("=")[1].trim();
                        String location = data[4].split("=")[1].trim();
                        String officer = data[9].split("=")[1].trim();
                        String status = data[10].split("=")[1].trim();
                        System.out.format(format, caseId, crimeType, location, status, officer);
                        reportsFound = true;
                    }
                }
            } catch (IOException e) {
                System.out.println("Error reading crime reports file.");
            }

            if (!reportsFound) {
                System.out.println("| No reports found matching the criteria.                                         |");
            }
            System.out.format("+----------+-----------------+----------------------+-----------------+-----------------+%n");
        }

        /**
         * Displays all details for a single specified case.
         * @param fileName The file to read reports from.
         * @param caseIdToView The specific Case ID to display.
         */
        public static void viewFullCaseDetails(String fileName, String caseIdToView) {
            boolean caseFound = false;
            try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split("\\|~\\|");
                    if (data.length > 1 && data[1].split("=")[1].trim().equals(caseIdToView)) {
                        caseFound = true;
                        System.out.println("\n--- A-Z Details for Case ID: " + caseIdToView + " ---");
                        System.out.println("Reporter ID:       " + data[0].split("=")[1].trim());
                        System.out.println("Crime Type:        " + data[2].split("=")[1].trim());
                        System.out.println("Description:       " + data[3].split("=")[1].trim());
                        System.out.println("Location:          " + data[4].split("=")[1].trim());
                        System.out.println("Date of Incident:  " + data[5].split("=")[1].trim());
                        System.out.println("Status:            " + data[10].split("=")[1].trim());
                        System.out.println("Assigned Officer:  " + data[9].split("=")[1].trim());
                        System.out.println("\n--- People Involved ---");
                        System.out.println("Victim(s):         " + data[7].split("=", 2)[1]);
                        System.out.println("Suspect(s):        " + data[6].split("=", 2)[1]);
                        System.out.println("Witness(es):       " + data[8].split("=", 2)[1]);
                        System.out.println("------------------------------------");
                        break;
                    }
                }
            } catch (IOException e) {
                System.out.println("Error reading file.");
            }
            if (!caseFound) {
                System.out.println("--> No case found with ID: " + caseIdToView);
            }
        }
}

