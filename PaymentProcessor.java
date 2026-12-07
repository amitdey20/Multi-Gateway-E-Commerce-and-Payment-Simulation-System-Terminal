import java.time.LocalDate;
import java.util.Scanner;

public class PaymentProcessor {
    // All MFS and Cards
    private String[] mfsList = {
        "bKash", "Nagad", "Rocket", "Upay", "CellFin", "mCash", "SureCash",
        "tap", "OK Wallet", "MYCash", "Islamic Wallet", "Meghna Pay",
        "Pathao Pay", "FirstCash", "TeleCash", "UCash"
    };

    // MFS count + 1 card option
    public int getMethodCount() {
        return mfsList.length + 1;
    }

    public void printMethods() {
        for (int i = 0; i < mfsList.length; i++) {
            System.out.println((i + 1) + ". " + mfsList[i]);
        }
        System.out.println((mfsList.length + 1) + ". Card Payment");
        System.out.println("0. Back");
    }

    public boolean processPayment(Scanner scanner, int method, int amount, User user) {
        if (method == mfsList.length + 1) {
            return cardPayment(scanner, amount, user);
        }
        return mobilePayment(scanner, mfsList[method - 1], amount, user);
    }

    private boolean mobilePayment(Scanner scanner, String serviceName, int amount, User user) {
        System.out.println("\n--- " + serviceName + " Payment (type 0 to go back) ---");
        connecting();

        String account = InputHelper.readPhone(scanner, "Enter your 11-digit " + serviceName + " number: ");
        if (account == null) {
            return false;
        }

        // OTP sent to the number
        if (!InputHelper.verifyOtp(scanner, account)) {
            System.out.println("\nPayment Cancelled! OTP was not verified.");
            return false;
        }

        if (InputHelper.readDigits(scanner, "Enter your PIN (4-5 digits, 0 = Back): ", 4, 5) == null) {
            return false;
        }

        paymentDone(serviceName, amount, user);
        return true;
    }

    private boolean cardPayment(Scanner scanner, int amount, User user) {
        System.out.println("\n--- Card Payment (type 0 to go back) ---");
        connecting();

        if (InputHelper.readDigits(scanner, "Enter your 16-digit Card Number: ", 16, 16) == null) {
            return false;
        }

        int month = InputHelper.readInt(scanner, "Enter Expiry Month (1-12, 0 = Back): ", 0, 12);
        if (month == 0) {
            return false;
        }
        int year = InputHelper.readInt(scanner, "Enter Expiry Year (YYYY, 0 = Back): ", 0, 2100);
        if (year == 0) {
            return false;
        }

        // expiry date must not be in the past
        LocalDate today = LocalDate.now();
        if (year < today.getYear() || (year == today.getYear() && month < today.getMonthValue())) {
            System.out.println("\nPayment Failed! This card is expired.");
            return false;
        }

        if (InputHelper.readDigits(scanner, "Enter 3-digit CVC/CVV (0 = Back): ", 3, 3) == null) {
            return false;
        }

        // bank OTP sent to the user's registered phone
        if (!InputHelper.verifyOtp(scanner, user.getPhone())) {
            System.out.println("\nPayment Cancelled! OTP was not verified.");
            return false;
        }

        paymentDone("Card", amount, user);
        return true;
    }

    private void connecting() {
        InputHelper.animate("Connecting to payment service [", "=", 10, 100, "]");
    }

    // Processing animation and the success message
    private void paymentDone(String via, int amount, User user) {
        InputHelper.animate("\nProcessing payment ", ".", 6, 400, " DONE\n");
        System.out.println("Payment Successful of " + amount + " Taka via " + via + "!");
        System.out.println("Thank you, " + user.getName() + "!");
    }
}
