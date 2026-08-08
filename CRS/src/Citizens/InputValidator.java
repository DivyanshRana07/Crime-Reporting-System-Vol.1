package Citizens;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputValidator {

    private static final int MIN_NAME_LENGTH = 2; // Minimum length for names
    private static final int MIN_PASSWORD_LENGTH = 6; // Minimum length for passwords

    /**
     * Prompts the user for an ID and validates that it is exactly 12 digits.
     * Optionally allows the user to enter "0" to exit the current input sequence.
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @param allowExit If true, "0" can be entered to exit. If false, "0" is treated as an invalid ID.
     * @return A valid 12-digit ID string, or "0" if allowExit is true and "0" was entered.
     */
    public static String getValidatedId(Scanner sc, String prompt, boolean allowExit) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();

            if (allowExit && input.equals("0")) {
                return input; // User chose to exit
            }

            if (input.matches("\\d{12}")) {
                // Ensure "0" is not considered a valid ID if it's meant to be just an ID.
                // However, if the pattern matches 12 digits, it's a valid ID for other purposes.
                // The explicit "allowExit" check handles the "0 to exit" logic.
                return input;
            } else {
                System.out.println("--> Invalid ID. Must be exactly 12 digits. Please try again.");
            }
        }
    }

    /**
     * Prompts the user for a string and validates that it contains only letters and spaces,
     * and meets a minimum length requirement.
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @return A valid string containing only letters and spaces.
     */
    public static String getValidatedString(Scanner sc, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (input.matches("[a-zA-Z\\s]+") && input.length() >= MIN_NAME_LENGTH && !input.isEmpty()) {
                return input;
            } else {
                System.out.println("--> Invalid input. Please use only letters and spaces, and ensure it's at least " + MIN_NAME_LENGTH + " characters long. Please try again.");
            }
        }
    }

    /**
     * Prompts the user for a phone number and validates that it is exactly 10 digits.
     * Allows the user to enter "0" to exit.
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @return A valid 10-digit phone number string, or "0" if the user wants to exit.
     */
    public static String getValidatedPhoneNumber(Scanner sc, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();

            if (input.equals("0")) {
                return input; // User chose to exit
            }

            if (input.matches("\\d{10}")) {
                return input;
            } else {
                System.out.println("--> Invalid phone number. Must be exactly 10 digits. Please try again.");
            }
        }
    }

    /**
     * Prompts the user for a date and validates its format (YYYY/MM/DD).
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @return A valid date string in YYYY/MM/DD format.
     */
    public static String getValidatedDate(Scanner sc, String prompt) {
        String input;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        while (true) {
            System.out.print(prompt + " (YYYY/MM/DD): ");
            input = sc.nextLine().trim();
            try {
                LocalDate.parse(input, formatter);
                return input;
            } catch (DateTimeParseException e) {
                System.out.println("--> Invalid date format. Please use YYYY/MM/DD. Please try again.");
            }
        }
    }

    /**
     * Prompts for and validates a password.
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @return A valid password string.
     */
    public static String getValidatedPassword(Scanner sc, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt + " (min " + MIN_PASSWORD_LENGTH + " chars): ");
            input = sc.nextLine().trim();
            if (input.length() >= MIN_PASSWORD_LENGTH && !input.contains(",") && !input.contains("|~|")) {
                return input;
            } else {
                System.out.println("--> Invalid password. Must be at least " + MIN_PASSWORD_LENGTH + " characters and cannot contain commas or '|~|'. Please try again.");
            }
        }
    }

    /**
     * Prompts for and validates an email address.
     * @param sc The Scanner instance.
     * @param prompt The message to show the user.
     * @return A valid email address string.
     */
    public static String getValidatedEmail(Scanner sc, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (input.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
                return input;
            } else {
                System.out.println("--> Invalid email format. Please try again.");
            }
        }
    }
}