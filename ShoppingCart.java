import java.util.Scanner;

public class ShoppingCart {
    public static final int BACK = 0;
    public static final int CHECKOUT = 1;

    private Catalog catalog;
    private Membership membership;
    private boolean member;
    private int[] quantities;   // quantity of each product

    public ShoppingCart(Catalog catalog, Membership membership) {
        this.catalog = catalog;
        this.membership = membership;
        this.quantities = new int[catalog.size()];
    }

    public void setMember(boolean member) {
        this.member = member;
    }

    // Returns CHECKOUT or BACK
    public int shop(Scanner scanner) {
        while (true) {
            int n = catalog.size();
            System.out.println("\n==============================================");
            System.out.println("            CHOCOLALA LAND SHOP");
            System.out.println("==============================================");
            if (member) {
                System.out.println("* Member: extra " + membership.getDiscountPercent() + "% off at checkout *");
            }
            if (n == 0) {
                System.out.println("(no products available right now)");
            }
            for (int i = 0; i < n; i++) {
                System.out.println((i + 1) + ". " + ShopOwner.describe(catalog.get(i)));
            }
            System.out.println((n + 1) + ". Remove Item from Cart");
            System.out.println((n + 2) + ". Checkout & Pay");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(scanner, "\nSelect an option: ", 0, n + 2);

            if (choice == 0) {
                return BACK;
            } else if (choice == n + 2) {
                if (getItemCount() == 0) {
                    System.out.println("\nYour cart is empty! Please select at least one item.");
                } else {
                    return CHECKOUT;
                }
            } else if (choice == n + 1) {
                removeItem(scanner);
            } else {
                addItem(choice - 1);
            }
        }
    }

    private void addItem(int index) {
        quantities[index]++;
        Product p = catalog.get(index);
        System.out.println("\n--> Added " + p.getName() + " (" + p.getFinalPrice() + " Taka) to Cart.\n");
        printCartFormat();
    }

    private void removeItem(Scanner scanner) {
        if (getItemCount() == 0) {
            System.out.println("\nYour cart is already empty!");
            return;
        }

        System.out.println("\n--- Current Items in Cart ---");
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) {
                System.out.println((i + 1) + ". " + catalog.get(i).getName() + " - Quantity: " + quantities[i]);
            }
        }

        int number = InputHelper.readInt(scanner,
                "\nEnter the product number you want to remove (0 = Back): ", 0, catalog.size());
        if (number == 0) {
            return;
        }

        int index = number - 1;
        if (quantities[index] > 0) {
            quantities[index]--;
            System.out.println("\n--> Removed 1 " + catalog.get(index).getName() + " from Cart.\n");
            printCartFormat();
        } else {
            System.out.println("\nThat item is not in your cart!");
        }
    }

    public void printCartFormat() {
        System.out.println("CURRENT CART");
        System.out.println("------------------------------------------");
        for (int i = 0; i < quantities.length; i++) {
            if (quantities[i] > 0) {
                Product p = catalog.get(i);
                System.out.printf("%-24s x%-2d = %d Taka%n", p.getName(), quantities[i],
                        quantities[i] * p.getFinalPrice());
            }
        }
        System.out.println("------------------------------------------");
        System.out.println("Total items: " + getItemCount());
        if (member) {
            System.out.println("Subtotal: " + getSubtotal() + " Taka");
            System.out.println("Member discount (" + membership.getDiscountPercent() + "%): -"
                    + getMemberDiscount() + " Taka");
        }
        System.out.println("Total price: " + getTotalPrice() + " Taka");
    }

    public int getItemCount() {
        int count = 0;
        for (int q : quantities) {
            count += q;
        }
        return count;
    }

    // Total after product discounts, before membership discount
    public int getSubtotal() {
        int sum = 0;
        for (int i = 0; i < quantities.length; i++) {
            sum += quantities[i] * catalog.get(i).getFinalPrice();
        }
        return sum;
    }

    public int getMemberDiscount() {
        if (!member) {
            return 0;
        }
        return getSubtotal() * membership.getDiscountPercent() / 100;
    }

    public int getTotalPrice() {
        return getSubtotal() - getMemberDiscount();
    }
}
