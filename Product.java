/**
 * One product in the catalog.
 *
 * A single Product object is referenced by both the price-ordered BST and the
 * hash table, so the two structures always show the same data (spec: "The hash
 * table and BST must reference the same product objects and remain synchronized").
 */
public class Product {

    private final int productId;   // assigned once by Store, never reused
    private String name;
    private String category;
    private int price;             // positive whole number
    private int stock;             // zero allowed, never negative

    public Product(int productId, String name, String category, int price, int stock) {
        if (price <= 0) {
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("stock may not be negative");
        }
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isOutOfStock() {
        return stock == 0;
    }

    /** Used by a price update: the BST node is deleted first, then the price changes, then reinserted. */
    public void setPrice(int newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        price = newPrice;
    }

    public void setStock(int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("stock may not be negative");
        }
        stock = newStock;
    }

    /** Called only after checkout has validated the whole cart against current stock. */
    public void reserve(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("reserved quantity must be positive");
        }
        if (amount > stock) {
            throw new IllegalStateException("stock would go below zero");
        }
        stock -= amount;
    }

    /** Single-line description used by every display() in the system. */
    public String oneLine() {
        String flag = (stock == 0) ? "   [OUT OF STOCK]" : "";
        return String.format("#%d  %-14s %-12s price=%5d  stock=%3d%s",
                productId, name, category, price, stock, flag);
    }

    public void display() {
        System.out.println("  " + oneLine());
    }
}

