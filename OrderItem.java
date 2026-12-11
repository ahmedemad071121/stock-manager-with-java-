/**
 * One line of a placed order. Name, quantity and unit price are copied at
 * checkout time, so a pending order keeps its original prices even if the
 * catalog price changes afterwards.
 */
public class OrderItem {

    private final int productId;
    private final String name;
    private final int quantity;
    private final int unitPrice;

    public OrderItem(int productId, String name, int quantity, int unitPrice) {
        this.productId = productId;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int lineTotal() {
        return quantity * unitPrice;
    }

    public void display() {
        System.out.printf("    #%d  %-14s %2d x %5d = %7d%n",
                productId, name, quantity, unitPrice, lineTotal());
    }
}

