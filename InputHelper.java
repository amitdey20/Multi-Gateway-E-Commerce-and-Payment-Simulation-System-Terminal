import java.util.Random;
import java.util.Scanner;

public class InputHelper {

    // BD mobile number
    public static boolean isValidPhone(String s) {
        return s.matches("01[3-9][0-9]{8}");
    }

    // Read a number between min and max
    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }

    // Read a name (min 2 characters) or if the user types 0 (back)
    public static String readName(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = scanner.nextLine().trim();
            if (name.equals("0")) {
                return null;
            }
            if (name.length() >= 2) {
                return name.replace("\t", " ");
            }
            System.out.println("Name must be at least 2 characters.");
        }
    }

    // Read a phone number or if the user types 0 (back)
    public static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String phone = scanner.nextLine().trim();
            if (phone.equals("0")) {
                return null;
            }
            if (isValidPhone(phone)) {
                return phone;
            }
            System.out.println("Invalid number! You must use a valid BD mobile number (11 digits).");
        }
    }

    // Read only digits or if the user types 0 (back)
    public static String readDigits(Scanner scanner, String prompt, int minLen, int maxLen) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return null;
            }
            if (input.matches("[0-9]+") && input.length() >= minLen && input.length() <= maxLen) {
                return input;
            }
            if (minLen == maxLen) {
                System.out.println("Invalid input! Must be exactly " + minLen + " digits.");
            } else {
                System.out.println("Invalid input! Must be " + minLen + " to " + maxLen + " digits.");
            }
        }
    }

    // Read a new password or the user types 0 (back)
    // Rules: min 6 chars, lowercase, uppercase, number, special character, no spaces
    public static String readNewPassword(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String password = scanner.nextLine();
            if (password.equals("0")) {
                return null;
            }

            // collect everything that is wrong, then show it all at once
            String problems = "";
            if (password.length() < 6) {
                problems += "\n - At least 6 characters";
            }
            if (!password.matches(".*[a-z].*")) {
                problems += "\n - One lowercase letter";
            }
            if (!password.matches(".*[A-Z].*")) {
                problems += "\n - One uppercase letter";
            }
            if (!password.matches(".*[0-9].*")) {
                problems += "\n - One number";
            }
            if (!password.matches(".*[^A-Za-z0-9\\s].*")) {
                problems += "\n - One special character";
            }
            if (password.matches(".*\\s.*")) {
                problems += "\n - Remove the spaces";
            }

            if (problems.isEmpty()) {
                return password;
            }
            System.out.println("Your password still needs:" + problems + "\n");
        }
    }

    // Print a start text
    public static void animate(String start, String symbol, int count, int ms, String end) {
        System.out.print(start);
        try {
            for (int i = 0; i < count; i++) {
                System.out.print(symbol);
                Thread.sleep(ms);
            }
        } catch (InterruptedException e) {
            // ignore
        }
        System.out.println(end);
    }

    // Send an OTP to the phone number and check it.
    public static boolean verifyOtp(Scanner scanner, String phone) {
        String masked = phone.substring(0, 3) + "*****" + phone.substring(8);
        animate("\nSending OTP to " + masked + " ", ".", 5, 300, " Sent!");

        int otp = 1000 + new Random().nextInt(9000);
        System.out.println("Simulation - Your OTP is: " + otp);

        for (int attempt = 1; attempt <= 3; attempt++) {
            int entered = readInt(scanner, "Enter the OTP (0 = Back): ", 0, 999999);
            if (entered == 0) {
                return false;
            }
            if (entered == otp) {
                System.out.println("OTP verified!");
                return true;
            }
            System.out.println("Incorrect OTP. Attempts remaining: " + (3 - attempt));
        }
        return false;
    }
}