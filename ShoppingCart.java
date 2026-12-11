/**
 * The single active customer cart: a singly linked list of line items.
 * Each line stores a product ID and a quantity; adding the same product again
 * increases the existing quantity instead of adding a second line.
 */
public class ShoppingCart {

    private static final class Node {
        private int productId;
        private int quantity;
        private Node next;

        Node(int productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    private Node head;
    private int count;   // number of line items

    public int count() {
        return count;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public boolean contains(int productId) {
        for (Node current = head; current != null; current = current.next) {
            if (current.productId == productId) {
                return true;
            }
        }
        return false;
    }

    public int quantityOf(int productId) {
        for (Node current = head; current != null; current = current.next) {
            if (current.productId == productId) {
                return current.quantity;
            }
        }
        return 0;
    }

    /** Adds quantity, or increases the quantity of an existing line. */
    public void addOrIncrease(int productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be a positive whole number");
        }
        for (Node current = head; current != null; current = current.next) {
            if (current.productId == productId) {
                current.quantity += quantity;
                return;
            }
        }
        Node node = new Node(productId, quantity);
        if (head == null) {
            head = node;
        } else {
            Node tail = head;
            while (tail.next != null) {
                tail = tail.next;
            }
            tail.next = node;
        }
        count++;
    }

    public boolean remove(int productId) {
        Node previous = null;
        for (Node current = head; current != null; current = current.next) {
            if (current.productId == productId) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }
                count--;
                return true;
            }
            previous = current;
        }
        return false;
    }

    public void clear() {
        head = null;
        count = 0;
    }

    public int totalQuantity() {
        int total = 0;
        for (Node current = head; current != null; current = current.next) {
            total += current.quantity;
        }
        return total;
    }

    /** Position-based access so callers can walk the cart without seeing the nodes. */
    public int productIdAt(int index) {
        return nodeAt(index).productId;
    }

    public int quantityAt(int index) {
        return nodeAt(index).quantity;
    }

    private Node nodeAt(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("cart line " + index + " does not exist");
        }
        Node current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current;
    }

    public void display() {
        System.out.println("  Cart (linked list): " + count + " line(s), " + totalQuantity() + " item(s)");
        if (head == null) {
            System.out.println("    (cart is empty)");
            return;
        }
        for (Node current = head; current != null; current = current.next) {
            System.out.println("    product #" + current.productId + "  quantity " + current.quantity);
        }
    }
}

