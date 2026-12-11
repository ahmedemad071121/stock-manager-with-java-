/**
 * Hash table for product-ID lookup: 11 buckets, separate chaining.
 * Buckets hold references to the same Product objects the BST holds.
 */
public class ProductHashTable {

    /** Fixed bucket count required by the spec, kept as a constant. */
    public static final int BUCKETS = 11;

    private static final class Node {
        private Product product;
        private Node next;

        Node(Product product) {
            this.product = product;
        }
    }

    private final Node[] buckets = new Node[BUCKETS];
    private int count;

    private int bucketOf(int productId) {
        return productId % BUCKETS;
    }

    /** Inserts a product. Returns false when the ID is already present. */
    public boolean insert(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("cannot insert a null product");
        }
        int index = bucketOf(product.getProductId());
        for (Node current = buckets[index]; current != null; current = current.next) {
            if (current.product.getProductId() == product.getProductId()) {
                return false;
            }
        }
        Node node = new Node(product);
        node.next = buckets[index];
        buckets[index] = node;
        count++;
        return true;
    }

    public Product get(int productId) {
        int index = bucketOf(productId);
        for (Node current = buckets[index]; current != null; current = current.next) {
            if (current.product.getProductId() == productId) {
                return current.product;
            }
        }
        return null;
    }

    public boolean contains(int productId) {
        return get(productId) != null;
    }

    public Product remove(int productId) {
        int index = bucketOf(productId);
        Node previous = null;
        for (Node current = buckets[index]; current != null; current = current.next) {
            if (current.product.getProductId() == productId) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                count--;
                return current.product;
            }
            previous = current;
        }
        return null;
    }

    public int count() {
        return count;
    }

    public int bucketCount() {
        return BUCKETS;
    }

    /** Length of the longest chain, used by the dashboard. */
    public int longestChain() {
        int longest = 0;
        for (int i = 0; i < BUCKETS; i++) {
            int length = 0;
            for (Node current = buckets[i]; current != null; current = current.next) {
                length++;
            }
            if (length > longest) {
                longest = length;
            }
        }
        return longest;
    }

    public void display() {
        System.out.println("  Hash table: " + BUCKETS + " buckets, separate chaining, " + count + " product(s):");
        for (int i = 0; i < BUCKETS; i++) {
            System.out.print("    bucket " + i + ": ");
            if (buckets[i] == null) {
                System.out.println("(empty)");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (Node current = buckets[i]; current != null; current = current.next) {
                line.append("#").append(current.product.getProductId())
                        .append(" (").append(current.product.getName()).append(")");
                if (current.next != null) {
                    line.append(" -> ");
                }
            }
            System.out.println(line);
        }
    }
}

