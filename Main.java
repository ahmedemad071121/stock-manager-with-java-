import java.util.Scanner;

/**
 * Console front end for the Smart E-Commerce System.
 *
 * It only reads input and prints results; every rule lives in Store and the
 * data structures. Input is read line by line so a scripted session can be piped
 * in with "java Main < session.txt". A line starting with '#' is echoed as a
 * section marker and otherwise ignored, which keeps the script readable.
 */
public class Main {

    private static final Scanner IN = new Scanner(System.in);
    private static final Store STORE = new Store();

    /** Batch mode prints one line per operation instead of the whole menu each time (used for scripted runs). */
    private static boolean batch = false;

    public static void main(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if ("--batch".equals(args[i])) {
                batch = true;
            }
        }
        printBanner();
        boolean running = true;
        while (running) {
            if (!batch) {
                printMenu();
            }
            String line = readLine("Choice: ");
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#")) {
                if (!batch) {
                    System.out.println(line);
                }
                continue;
            }
            int choice;
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ! Please enter a menu number.");
                continue;
            }
            if (batch) {
                System.out.println(">> " + choice + ") " + menuTitle(choice));
            }
            try {
                running = handle(choice);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  -> Rejected: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Session ended.");
    }

    private static void printBanner() {
        System.out.println("======================================================");
        System.out.println("  SMART E-COMMERCE SYSTEM");
        System.out.println("  BST catalog + 11-bucket hash table + linked-list cart");
        System.out.println("  + circular order queue (5) + recent-history stack (10)");
        System.out.println("======================================================");
    }

    private static void printMenu() {
        System.out.println("------------------------------------------------------");
        System.out.println(" ADMIN");
        System.out.println("   1) Add product          2) Remove product by ID");
        System.out.println("   3) Update price         4) Update stock");
        System.out.println("   5) Dashboard            6) Display tree structure");
        System.out.println("   7) Tree statistics      8) Preorder / postorder");
        System.out.println("   9) Display hash table");
        System.out.println(" CUSTOMER");
        System.out.println("  10) Browse ascending    11) Browse descending");
        System.out.println("  12) Search by ID        13) Search exact price");
        System.out.println("  14) Search price range  15) Closest to budget");
        System.out.println("  16) Top K cheapest      17) Top K most expensive");
        System.out.println(" CART AND ORDERS");
        System.out.println("  18) Add to cart         19) Remove from cart");
        System.out.println("  20) Show cart           21) Place order (checkout)");
        System.out.println("  22) Pending orders      23) Process next order (FIFO)");
        System.out.println(" RECENTLY VIEWED");
        System.out.println("  24) Show history        25) Clear history");
        System.out.println("   0) Exit");
        System.out.println("------------------------------------------------------");
    }

    /** Returns false when the session should end. */
    private static boolean handle(int choice) {
        switch (choice) {
            case 1: {
                String name = readLine("  product name: ");
                String category = readLine("  category: ");
                int price = readInt("  price (whole number > 0): ");
                int stock = readInt("  stock (whole number >= 0): ");
                Product product = STORE.addProduct(name, category, price, stock);
                System.out.println("  -> Added " + product.oneLine());
                return true;
            }
            case 2: {
                int id = readInt("  product ID to remove: ");
                System.out.println("  -> " + STORE.removeProduct(id));
                return true;
            }
            case 3: {
                int id = readInt("  product ID: ");
                int price = readInt("  new price (> 0): ");
                System.out.println("  -> " + STORE.updatePrice(id, price));
                return true;
            }
            case 4: {
                int id = readInt("  product ID: ");
                int stock = readInt("  new stock (>= 0): ");
                System.out.println("  -> " + STORE.updateStock(id, stock));
                return true;
            }
            case 5:
                STORE.displayDashboard();
                return true;
            case 6:
                STORE.displayTree();
                return true;
            case 7:
                STORE.displayStatistics();
                return true;
            case 8:
                STORE.displayPreorderPostorder();
                return true;
            case 9:
                STORE.displayHashTable();
                return true;
            case 10:
                STORE.displayAscending();
                return true;
            case 11:
                STORE.displayDescending();
                return true;
            case 12: {
                int id = readInt("  product ID: ");
                Product product = STORE.searchById(id);
                System.out.println("  -> found " + product.oneLine());
                return true;
            }
            case 13: {
                int price = readInt("  exact price: ");
                Product[] matches = STORE.searchPrice(price);
                STORE.printProducts("Products priced exactly " + price + " (all matches)", matches);
                return true;
            }
            case 14: {
                int min = readInt("  minimum price: ");
                int max = readInt("  maximum price: ");
                Product[] matches = STORE.searchRange(min, max);
                STORE.printProducts("Products priced " + min + " to " + max + " inclusive", matches);
                return true;
            }
            case 15: {
                int budget = readInt("  budget: ");
                Product closest = STORE.findClosest(budget);
                if (closest == null) {
                    System.out.println("  -> the catalog is empty, no recommendation");
                } else {
                    System.out.println("  -> closest to budget " + budget + " (ties: lower price, then lower ID):");
                    System.out.println("     " + closest.oneLine());
                }
                return true;
            }
            case 16: {
                int k = readInt("  K: ");
                STORE.printProducts("Top " + k + " cheapest (BST, stops after K)", STORE.topKCheapest(k));
                return true;
            }
            case 17: {
                int k = readInt("  K: ");
                STORE.printProducts("Top " + k + " most expensive (BST, stops after K)", STORE.topKExpensive(k));
                return true;
            }
            case 18: {
                int id = readInt("  product ID: ");
                int quantity = readInt("  quantity (> 0): ");
                System.out.println("  -> " + STORE.addToCart(id, quantity));
                return true;
            }
            case 19: {
                int id = readInt("  product ID: ");
                System.out.println("  -> " + STORE.removeFromCart(id));
                return true;
            }
            case 20:
                STORE.displayCart();
                return true;
            case 21: {
                Order order = STORE.checkout();
                System.out.println("  -> order #" + order.getOrderId() + " placed, stock reserved, cart cleared");
                order.display();
                return true;
            }
            case 22:
                STORE.displayPendingOrders();
                return true;
            case 23: {
                Order order = STORE.processNextOrder();
                System.out.println("  -> processing order #" + order.getOrderId()
                        + " (removed from the queue; stock was reserved at checkout, not now)");
                order.display();
                return true;
            }
            case 24:
                STORE.displayRecentHistory();
                return true;
            case 25:
                STORE.clearRecentHistory();
                System.out.println("  -> recent history cleared");
                return true;
            case 0:
                return false;
            default:
                System.out.println("  ! There is no menu option " + choice + ".");
                return true;
        }
    }

    private static String readLine(String prompt) {
        if (!batch) {
            System.out.print(prompt);
        }
        if (!IN.hasNextLine()) {
            return null;
        }
        String line = IN.nextLine();
        if (batch) {
            String trimmed = line.trim();
            System.out.println(trimmed.startsWith("#") ? trimmed : prompt + trimmed);
        }
        return line;
    }

    /** Short name of a menu option, used by the batch transcript. */
    private static String menuTitle(int choice) {
        switch (choice) {
            case 1: return "Add product";
            case 2: return "Remove product by ID";
            case 3: return "Update price";
            case 4: return "Update stock";
            case 5: return "Dashboard";
            case 6: return "Display tree structure";
            case 7: return "Tree statistics";
            case 8: return "Preorder / postorder";
            case 9: return "Display hash table";
            case 10: return "Browse ascending";
            case 11: return "Browse descending";
            case 12: return "Search by ID";
            case 13: return "Search exact price";
            case 14: return "Search price range";
            case 15: return "Closest to budget";
            case 16: return "Top K cheapest";
            case 17: return "Top K most expensive";
            case 18: return "Add to cart";
            case 19: return "Remove from cart";
            case 20: return "Show cart";
            case 21: return "Place order (checkout)";
            case 22: return "Pending orders";
            case 23: return "Process next order (FIFO)";
            case 24: return "Show history";
            case 25: return "Clear history";
            case 0: return "Exit";
            default: return "unknown option";
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line == null) {
                throw new IllegalStateException("input ended");
            }
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("  ! Not a whole number, try again.");
            }
        }
    }
}

