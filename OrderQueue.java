/**
 * Pending orders in a circular queue with a fixed capacity of 5.
 * FIFO: the order at the front is the oldest and is processed first.
 */
public class OrderQueue {

    /** Fixed capacity required by the spec, kept as a constant. */
    public static final int CAPACITY = 5;

    private final Order[] orders = new Order[CAPACITY];
    private int front;
    private int count;

    public int count() {
        return count;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == CAPACITY;
    }

    /** Adds an order at the rear. Returns false when the queue is full. */
    public boolean enqueue(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("cannot enqueue a null order");
        }
        if (isFull()) {
            return false;
        }
        orders[(front + count) % CAPACITY] = order;
        count++;
        return true;
    }

    /** Removes and returns the oldest order, or null when the queue is empty. */
    public Order dequeue() {
        if (isEmpty()) {
            return null;
        }
        Order order = orders[front];
        orders[front] = null;
        front = (front + 1) % CAPACITY;
        count--;
        return order;
    }

    public Order peek() {
        return isEmpty() ? null : orders[front];
    }

    /** True when any pending order contains this product (used to block product removal). */
    public boolean containsProduct(int productId) {
        for (int i = 0; i < count; i++) {
            Order order = orders[(front + i) % CAPACITY];
            for (int j = 0; j < order.getItemCount(); j++) {
                if (order.itemAt(j).getProductId() == productId) {
                    return true;
                }
            }
        }
        return false;
    }

    public void display() {
        System.out.println("  Pending orders (circular queue, capacity " + CAPACITY + "): "
                + count + " waiting");
        if (count == 0) {
            System.out.println("    (no pending orders)");
            return;
        }
        for (int i = 0; i < count; i++) {
            Order order = orders[(front + i) % CAPACITY];
            System.out.printf("    %d) order #%d  %d line(s)  total %d%n",
                    i + 1, order.getOrderId(), order.getItemCount(), order.getTotal());
        }
    }
}

