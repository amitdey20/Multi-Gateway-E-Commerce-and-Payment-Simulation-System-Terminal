import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Register, login and forgot password.
// users.txt 
public class Authentication {
    private static final int NAME = 0;
    private static final int PHONE = 1;
    private static final int USERNAME = 2;
    private static final int PASSWORD = 3;
    private static final String FILE = "users.txt";

    // Returns the new user, or user went back
    public User registerUser(Scanner scanner) {
        System.out.println("\n----------- USER REGISTRATION (type 0 to go back) -----------");

        String name = InputHelper.readName(scanner, "Enter your full name: ");
        if (name == null) {
            return null;
        }

        String phone;
        while (true) {
            phone = InputHelper.readPhone(scanner, "Enter your 11-digit mobile number: ");
            if (phone == null) {
                return null;
            }
            if (findRecord(PHONE, phone) == null) {
                break;
            }
            System.out.println("This phone number is already registered. Use another one or log in.");
        }

        // OTP is sent the number
        if (!InputHelper.verifyOtp(scanner, phone)) {
            System.out.println("\nPhone number was not verified. Registration cancelled.");
            return null;
        }

        String username;
        while (true) {
            System.out.print("Create a username (3-20 letters/numbers/_): ");
            username = scanner.nextLine().trim();
            if (username.equals("0")) {
                return null;
            }
            if (!username.matches("[A-Za-z0-9_]{3,20}")) {
                System.out.println("Username must be 3-20 characters (letters, numbers, underscore).");
            } else if (username.matches("[0-9]{11}")) {
                System.out.println("Username cannot look like a phone number.");
            } else if (findRecord(USERNAME, username) != null) {
                System.out.println("That username is already taken. Try another one.");
            } else {
                break;
            }
        }

        String password = InputHelper.readNewPassword(scanner,
                "Create a password (min 6 characters, must use (a-z), (A-Z), (0-9), special character (e.g. @ # $ % !), 0 = Back): ");
        if (password == null) {
            return null;
        }

        // save to file
        List<String> lines = readLines();
        lines.add(name + "\t" + phone + "\t" + username + "\t" + password);
        saveLines(lines);

        System.out.println("\nRegistration Successful!");
        System.out.println("Welcome, " + name + "!");
        return new User(name, phone, username);
    }

    // Returns the user, or if the went back
    public User login(Scanner scanner) {
        System.out.println("\n----------- USER LOGIN -----------");
        if (readLines().isEmpty()) {
            System.out.println("\nNo registered accounts found. Please register first.");
            return null;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Enter username or phone number (0 = Back): ");
            String id = scanner.nextLine().trim();
            if (id.equals("0")) {
                return null;
            }
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            String[] rec = findRecord(USERNAME, id);
            if (rec == null) {
                rec = findRecord(PHONE, id);
            }

            if (rec != null && rec[PASSWORD].equals(password)) {
                System.out.println("\nLogin Successful!");
                System.out.println("Welcome, " + rec[NAME] + "!");
                return new User(rec[NAME], rec[PHONE], rec[USERNAME]);
            }

            System.out.println("Incorrect username/phone or password.");
            if (attempt < 3) {
                System.out.println("Attempts remaining: " + (3 - attempt) + "\n");
            }
        }
        System.out.println("\nToo many wrong attempts. If you forgot your password, choose 'Forgot Password'.");
        return null;
    }

    public void forgotPassword(Scanner scanner) {
        System.out.println("\n----------- FORGOT PASSWORD (type 0 to go back) -----------");
        if (readLines().isEmpty()) {
            System.out.println("\nNo registered accounts found. Please register first.");
            return;
        }

        String phone = InputHelper.readPhone(scanner, "Enter the mobile number you registered with: ");
        if (phone == null) {
            return;
        }

        String[] rec = findRecord(PHONE, phone);
        if (rec == null) {
            System.out.println("\nNo account found with that phone number.");
            return;
        }

        if (!InputHelper.verifyOtp(scanner, phone)) {
            System.out.println("\nPassword reset failed! OTP was not verified.");
            return;
        }

        System.out.println("\nYour username is: " + rec[USERNAME]);

        String newPassword;
        while (true) {
            newPassword = InputHelper.readNewPassword(scanner,
                    "Enter new password (min 6 characters, must use (a-z), (A-Z), (0-9), special character (e.g. @ # $ % !), 0 = Back): ");
            if (newPassword == null) {
                return;
            }
            System.out.print("Confirm new password: ");
            if (newPassword.equals(scanner.nextLine())) {
                break;
            }
            System.out.println("Passwords do not match. Try again.");
        }

        // change the password in the file
        List<String> lines = readLines();
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\t", -1);
            if (parts.length == 4 && parts[PHONE].equals(phone)) {
                parts[PASSWORD] = newPassword;
                lines.set(i, String.join("\t", parts));
                break;
            }
        }
        saveLines(lines);
        System.out.println("\nPassword changed successfully! Please log in with your new password.");
    }

    // Find a user by USERNAME or PHONE
    private String[] findRecord(int field, String value) {
        for (String line : readLines()) {
            String[] parts = line.split("\t", -1);
            if (parts.length == 4 && parts[field].equalsIgnoreCase(value)) {
                return parts;
            }
        }
        return null;
    }

    private List<String> readLines() {
        List<String> lines = new ArrayList<>();
        try {
            if (Files.exists(Paths.get(FILE))) {
                lines.addAll(Files.readAllLines(Paths.get(FILE)));
            }
        } catch (IOException e) {
            System.out.println("Could not read users file.");
        }
        return lines;
    }

    private void saveLines(List<String> lines) {
        try {
            Files.write(Paths.get(FILE), lines);
        } catch (IOException e) {
            System.out.println("Could not save users file.");
        }
    }
}