import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Shop owner (admin)
// owner.txt format
public class ShopOwner {

    public void run(Scanner scanner, Catalog catalog, Membership membership) {
        // first time owner has to register
        if (!Files.exists(Paths.get("owner.txt")) && !register(scanner)) {
            return;
        }

        String[] owner = login(scanner);
        if (owner == null) {
            return;
        }
        System.out.println("\nLogin Successful! Welcome, " + owner[0] + "!");

        while (true) {
            System.out.println("\n==============================================");
            System.out.println("               SHOP OWNER PANEL");
            System.out.println("==============================================");
            System.out.println("1. View Products");
            System.out.println("2. Add Product");
            System.out.println("3. Remove Product");
            System.out.println("4. Set / Remove Product Discount");
            System.out.println("5. Membership Settings (fee & discount)");
            System.out.println("6. Change Password");
            System.out.println("0. Back (Logout)");

            int choice = InputHelper.readInt(scanner, "Choose an option: ", 0, 6);
            if (choice == 1) {
                printProducts(catalog);
            } else if (choice == 2) {
                addProduct(scanner, catalog);
            } else if (choice == 3) {
                removeProduct(scanner, catalog);
            } else if (choice == 4) {
                setDiscount(scanner, catalog);
            } else if (choice == 5) {
                membershipSettings(scanner, membership);
            } else if (choice == 6) {
                changePassword(scanner);
            } else {
                System.out.println("\nLogged out from owner panel.");
                return;
            }
        }
    }

    // First time registration
    private boolean register(Scanner scanner) {
        System.out.println("\n----------- SHOP OWNER REGISTRATION (type 0 to go back) -----------");
        String name = InputHelper.readName(scanner, "Enter owner name: ");
        if (name == null) {
            return false;
        }

        String password = InputHelper.readNewPassword(scanner,
                "Create owner password (min 6 characters, must use (a-z), (A-Z), (0-9), special character (e.g. @ # $ % !), 0 = Back): ");
        if (password == null) {
            return false;
        }
        saveOwner(name, password);
        System.out.println("\nOwner registration successful! Please log in with your password.");
        return true;
    }

    // Returns the owner record, or went back
    private String[] login(Scanner scanner) {
        System.out.println("\n----------- SHOP OWNER LOGIN -----------");
        String[] owner = readOwner();
        if (owner == null) {
            return null;
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Enter owner password (0 = Back): ");
            String password = scanner.nextLine();
            if (password.equals("0")) {
                return null;
            }
            if (password.equals(owner[1])) {
                return owner;
            }
            System.out.println("Incorrect password.");
            if (attempt < 3) {
                System.out.println("Attempts remaining: " + (3 - attempt) + "\n");
            }
        }
        System.out.println("\nToo many wrong attempts. Access denied.");
        return null;
    }

    private void changePassword(Scanner scanner) {
        System.out.println("\n----------- CHANGE OWNER PASSWORD -----------");
        String[] owner = readOwner();
        if (owner == null) {
            return;
        }

        boolean correct = false;
        for (int attempt = 1; attempt <= 3 && !correct; attempt++) {
            System.out.print("Enter current password (0 = Back): ");
            String password = scanner.nextLine();
            if (password.equals("0")) {
                return;
            }
            if (password.equals(owner[1])) {
                correct = true;
            } else {
                System.out.println("Incorrect password.");
            }
        }
        if (!correct) {
            System.out.println("\nPassword change failed! Too many incorrect attempts.");
            return;
        }

        String newPassword = InputHelper.readNewPassword(scanner,
                "Enter new password (min 6 characters, must use (a-z), (A-Z), (0-9), special character (e.g. @ # $ % !), 0 = Back): ");
        if (newPassword == null) {
            return;
        }
        saveOwner(owner[0], newPassword);
        System.out.println("\nPassword changed successfully!");
    }

    // Change membership fee and discount
    private void membershipSettings(Scanner scanner, Membership membership) {
        while (true) {
            System.out.println("\n----------- MEMBERSHIP SETTINGS -----------");
            System.out.println("Current fee      : " + membership.getFee() + " Taka");
            System.out.println("Current discount : " + membership.getDiscountPercent() + "%");
            System.out.println("1. Change membership fee");
            System.out.println("2. Change membership discount");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(scanner, "Choose an option: ", 0, 2);
            if (choice == 0) {
                return;
            } else if (choice == 1) {
                int fee = InputHelper.readInt(scanner, "Enter new fee in Taka (0 = Back): ", 0, 100000);
                if (fee != 0) {
                    membership.setFee(fee);
                    System.out.println("\n--> Membership fee is now " + fee + " Taka.");
                }
            } else {
                int percent = InputHelper.readInt(scanner, "Enter new discount percent 1-90 (0 = Back): ", 0, 90);
                if (percent != 0) {
                    membership.setDiscountPercent(percent);
                    System.out.println("\n--> Membership discount is now " + percent + "%.");
                }
            }
        }
    }

    private String[] readOwner() {
        try {
            String[] parts = Files.readAllLines(Paths.get("owner.txt")).get(0).split("\t", -1);
            if (parts.length == 2) {
                return parts;
            }
            System.out.println("Owner file is wrong. Delete owner.txt and register again.");
        } catch (IOException e) {
            System.out.println("Could not read owner file.");
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Owner file is empty. Delete owner.txt and register again.");
        }
        return null;
    }

    private void saveOwner(String name, String password) {
        List<String> lines = new ArrayList<>();
        lines.add(name + "\t" + password);
        try {
            Files.write(Paths.get("owner.txt"), lines);
        } catch (IOException e) {
            System.out.println("Could not save owner file.");
        }
    }

    public static void printProducts(Catalog catalog) {
        System.out.println("\n--- Products ---");
        if (catalog.size() == 0) {
            System.out.println("(no products)");
            return;
        }
        for (int i = 0; i < catalog.size(); i++) {
            System.out.println((i + 1) + ". " + describe(catalog.get(i)));
        }
    }

    // Text for one product, used in the shop too
    public static String describe(Product p) {
        if (p.getDiscountPercent() > 0) {
            return p.getName() + " - " + p.getFinalPrice() + " Taka (" + p.getDiscountPercent()
                    + "% OFF, was " + p.getPrice() + ")";
        }
        return p.getName() + " - " + p.getPrice() + " Taka";
    }

    private void addProduct(Scanner scanner, Catalog catalog) {
        String name;
        while (true) {
            System.out.print("Enter product name (0 = Back): ");
            name = scanner.nextLine().trim();
            if (name.equals("0")) {
                return;
            }
            if (!name.isEmpty()) {
                break;
            }
            System.out.println("Name cannot be empty.");
        }
        int price = InputHelper.readInt(scanner, "Enter price in Taka (0 = Back): ", 0, 1000000);
        if (price == 0) {
            return;
        }
        catalog.add(name, price);
        System.out.println("\n--> Added " + name + " (" + price + " Taka).");
    }

    private void removeProduct(Scanner scanner, Catalog catalog) {
        if (catalog.size() == 0) {
            System.out.println("\nNo products to remove.");
            return;
        }
        printProducts(catalog);
        int n = InputHelper.readInt(scanner, "\nProduct number to remove (0 = Back): ", 0, catalog.size());
        if (n == 0) {
            return;
        }
        String name = catalog.get(n - 1).getName();
        catalog.remove(n - 1);
        System.out.println("\n--> Removed " + name + ".");
    }

    private void setDiscount(Scanner scanner, Catalog catalog) {
        if (catalog.size() == 0) {
            System.out.println("\nNo products available.");
            return;
        }
        printProducts(catalog);
        int n = InputHelper.readInt(scanner, "\nProduct number (0 = Back): ", 0, catalog.size());
        if (n == 0) {
            return;
        }
        int percent = InputHelper.readInt(scanner, "Discount percent (0-90, 0 = remove discount): ", 0, 90);
        catalog.setDiscount(n - 1, percent);
        System.out.println("\n--> Updated: " + describe(catalog.get(n - 1)));
    }
}