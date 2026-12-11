/**
 * Recently viewed products, most recent on top: a stack backed by an array of
 * product IDs with a fixed capacity of 10. When it is full, the whole history is
 * cleared before the new ID is pushed (spec rule).
 */
public class RecentStack {

    /** Fixed capacity required by the spec, kept as a constant. */
    public static final int CAPACITY = 10;

    private final int[] ids = new int[CAPACITY];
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

    /** Pushes a product ID; clears the history first if the stack is already full. */
    public void push(int productId) {
        if (isFull()) {
            clear();
        }
        ids[count++] = productId;
    }

    /** Removes and returns the most recent ID, or -1 when empty. */
    public int pop() {
        if (count == 0) {
            return -1;
        }
        return ids[--count];
    }

    public int peek() {
        return count == 0 ? -1 : ids[count - 1];
    }

    public void clear() {
        count = 0;
    }

    /** Copy of the IDs, most recent first. */
    public int[] toArray() {
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            out[i] = ids[count - 1 - i];
        }
        return out;
    }

    public void display() {
        System.out.println("  Recently viewed (stack, capacity " + CAPACITY + "): " + count + " entr"
                + (count == 1 ? "y" : "ies") + ", most recent first");
        if (count == 0) {
            System.out.println("    (history is empty)");
            return;
        }
        for (int i = count - 1; i >= 0; i--) {
            System.out.println("    product #" + ids[i]);
        }
    }
}

