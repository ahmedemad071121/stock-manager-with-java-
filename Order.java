/**
 * A placed order: immutable snapshot of what was bought, at which prices.
 * Orders live in the circular OrderQueue until they are processed.
 */
public class Order {

    private final int orderId;
    private final OrderItem[] items;
    private final int itemCount;
    private final int total;

    public Order(int orderId, OrderItem[] items) {
        this.orderId = orderId;
        this.itemCount = items.length;
        this.items = new OrderItem[itemCount];
        int sum = 0;
        for (int i = 0; i < itemCount; i++) {
            this.items[i] = items[i];
            sum += items[i].lineTotal();
        }
        this.total = sum;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getTotal() {
        return total;
    }

    public int getItemCount() {
        return itemCount;
    }

    public int size() {
        return itemCount;
    }

    public OrderItem itemAt(int index) {
        return items[index];
    }

    public int totalQuantity() {
        int q = 0;
        for (int i = 0; i < itemCount; i++) {
            q += items[i].getQuantity();
        }
        return q;
    }

    public void display() {
        System.out.println("  +---------------------------- RECEIPT ----------------------------");
        System.out.printf("  | Order #%d   %d line(s), %d item(s)%n", orderId, itemCount, totalQuantity());
        for (int i = 0; i < itemCount; i++) {
            items[i].display();
        }
        System.out.printf("  | TOTAL: %d%n", total);
        System.out.println("  +-----------------------------------------------------------------");
    }
}

