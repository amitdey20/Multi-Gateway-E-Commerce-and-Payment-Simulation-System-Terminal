import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Authentication auth = new Authentication();
        Catalog catalog = new Catalog();
        Membership membership = new Membership();
        ShopOwner owner = new ShopOwner();
        PaymentProcessor payment = new PaymentProcessor();

        System.out.println("==============================================");
        System.out.println("         WELCOME TO CHOCOLALA LAND");
        System.out.println("==============================================");

        while (true) {
            User user = loginMenu(scanner, auth, owner, catalog, membership);
            if (user == null) {
                break;   // user chose Exit
            }
            boolean paid = customerMenu(scanner, user, catalog, membership, payment);
            if (paid) {
                break;   // order paid, program ends
            }
            System.out.println("\nYou have been logged out.");
        }
        scanner.close();
    }

    // Returns the logged in user
    private static User loginMenu(Scanner scanner, Authentication auth, ShopOwner owner,
                                  Catalog catalog, Membership membership) {
        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Forgot Password");
            System.out.println("4. Shop Owner Login");
            System.out.println("0. Exit");
            int choice = InputHelper.readInt(scanner, "Choose an option: ", 0, 4);

            if (choice == 1) {
                User user = auth.registerUser(scanner);
                if (user != null) {
                    return user;
                }
            } else if (choice == 2) {
                User user = auth.login(scanner);
                if (user != null) {
                    return user;
                }
            } else if (choice == 3) {
                auth.forgotPassword(scanner);
            } else if (choice == 4) {
                owner.run(scanner, catalog, membership);
            } else {
                System.out.println("\nGoodbye!");
                return null;
            }
        }
    }

    // Returns true when the order is paid (program ends)
    private static boolean customerMenu(Scanner scanner, User user, Catalog catalog,
                                        Membership membership, PaymentProcessor payment) {
        ShoppingCart cart = null;

        while (true) {
            boolean member = membership.isMember(user.getPhone());
            System.out.println("\n==============================================");
            System.out.println("                 MAIN MENU");
            System.out.println("==============================================");
            if (member) {
                System.out.println("Membership: ACTIVE (" + membership.getDiscountPercent() + "% off every order)");
            } else {
                System.out.println("Membership: Not a member");
            }
            System.out.println("1. Shop");
            if (member) {
                System.out.println("2. Membership (already active)");
            } else {
                System.out.println("2. Buy Membership (" + membership.getFee() + " Taka, "
                        + membership.getDiscountPercent() + "% off all orders)");
            }
            System.out.println("0. Logout");

            int choice = InputHelper.readInt(scanner, "Choose an option: ", 0, 2);

            if (choice == 1) {
                if (cart == null) {
                    cart = new ShoppingCart(catalog, membership);
                }
                cart.setMember(member);
                int result = cart.shop(scanner);
                if (result == ShoppingCart.CHECKOUT) {
                    printSummary(user, cart, member, membership);
                    if (collectPayment(scanner, payment, cart.getTotalPrice(), user)) {
                        return true;
                    }
                }
            } else if (choice == 2) {
                if (member) {
                    System.out.println("\nYou are already a member!");
                } else {
                    System.out.println("\nMembership fee: " + membership.getFee() + " Taka. You get "
                            + membership.getDiscountPercent() + "% off every order on this phone number ("
                            + user.getPhone() + ").");
                    int confirm = InputHelper.readInt(scanner,
                            "Buy membership? (1 = Yes, 0 = Back): ", 0, 1);
                    if (confirm == 1) {
                        boolean paid = collectPayment(scanner, payment, membership.getFee(), user);
                        if (paid && membership.join(user.getPhone())) {
                            System.out.println("\nCongratulations! You are now a member. "
                                    + membership.getDiscountPercent() + "% discount will apply to your orders.");
                        }
                    }
                }
            } else {
                return false;
            }
        }
    }

    // Choose a payment method
    private static boolean collectPayment(Scanner scanner, PaymentProcessor payment, int amount, User user) {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("               Payment Methods");
            System.out.println("==============================================");
            System.out.println("Amount to pay: " + amount + " Taka");
            payment.printMethods();

            int method = InputHelper.readInt(scanner, "\nChoose option: ", 0, payment.getMethodCount());
            if (method == 0) {
                System.out.println("\nPayment not completed.");
                return false;
            }

            if (payment.processPayment(scanner, method, amount, user)) {
                return true;
            }
            System.out.println("\nPayment was not completed. Choose a method to try again, or 0 to go back.");
        }
    }

    private static void printSummary(User user, ShoppingCart cart, boolean member, Membership membership) {
        System.out.println("\n==============================================");
        System.out.println("               CART SUMMARY");
        System.out.println("==============================================");
        System.out.println("Customer Name : " + user.getName());
        System.out.println("Phone         : " + user.getPhone());
        if (member) {
            System.out.println("Membership    : Member (" + membership.getDiscountPercent() + "% off)");
        } else {
            System.out.println("Membership    : No");
        }
        System.out.println("Total Amount  : " + cart.getTotalPrice() + " Taka");
        System.out.println("\nFinal Items:");
        cart.printCartFormat();

        System.out.println("\n==============================================");
        System.out.println("               SHOP DETAILS");
        System.out.println("==============================================");
        System.out.println("Shop Name     : CHOCOLALA LAND");
        System.out.println("Shop Location : USTC, Foy's Lake, Zakir Hossain Road, Chattogram 4202");
        System.out.println("Email         : registrar@digdig.org");
        System.out.println("Phone Number  : +8809678632793");
    }
}
