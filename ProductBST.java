/**
 * Binary search tree for the product catalog.
 *
 * Key: price first, then product ID as the second key (smaller ID goes left).
 * Every node holds a reference to the same Product object that the hash table
 * holds, so a price or stock change made through either structure is visible
 * through both.
 *
 * Height is measured in levels: an empty tree has height 0, one node has 1.
 */
public class ProductBST {

    /** A tree node: product reference plus left/right references. */
    private static final class Node {
        private Product product;
        private Node left;
        private Node right;

        Node(Product product) {
            this.product = product;
        }
    }

    /** Small growable array helper (no built-in collections are used anywhere). */
    private static final class Collector {
        private Product[] items;
        private int count;

        Collector() {
            this(8);
        }

        Collector(int initialCapacity) {
            items = new Product[Math.max(1, initialCapacity)];
        }

        void add(Product product) {
            if (count == items.length) {
                Product[] bigger = new Product[items.length * 2];
                System.arraycopy(items, 0, bigger, 0, items.length);
                items = bigger;
            }
            items[count++] = product;
        }

        Product[] toArray() {
            Product[] out = new Product[count];
            System.arraycopy(items, 0, out, 0, count);
            return out;
        }
    }

    /** Best candidate so far for findClosest(). */
    private static final class Best {
        private Product product;
        private int distance = Integer.MAX_VALUE;
    }

    private Node root;
    private int size;

    // ------------------------------------------------------------------ size

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /** Compare two products by price, then by product ID. */
    private static int compare(Product a, Product b) {
        if (a.getPrice() != b.getPrice()) {
            return Integer.compare(a.getPrice(), b.getPrice());
        }
        return Integer.compare(a.getProductId(), b.getProductId());
    }

    // ---------------------------------------------------------------- insert

    /** Inserts a product. Returns false when a product with the same ID is already present. */
    public boolean insert(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("cannot insert a null product");
        }
        if (containsProductId(root, product.getProductId())) {
            return false;
        }
        root = insert(root, product);
        size++;
        return true;
    }

    private Node insert(Node node, Product product) {
        if (node == null) {
            return new Node(product);
        }
        if (compare(product, node.product) < 0) {
            node.left = insert(node.left, product);
        } else {
            node.right = insert(node.right, product);
        }
        return node;
    }

    private boolean containsProductId(Node node, int productId) {
        if (node == null) {
            return false;
        }
        if (node.product.getProductId() == productId) {
            return true;
        }
        return containsProductId(node.left, productId) || containsProductId(node.right, productId);
    }

    // ---------------------------------------------------------------- delete

    /**
     * Deletes the node that holds this product (matched on price + ID, i.e. the
     * current key). Handles the leaf, one-child and two-child cases.
     */
    public boolean delete(Product product) {
        if (product == null || root == null) {
            return false;
        }
        if (!containsKey(root, product)) {
            return false;
        }
        root = delete(root, product);
        size--;
        return true;
    }

    private boolean containsKey(Node node, Product product) {
        if (node == null) {
            return false;
        }
        int c = compare(product, node.product);
        if (c == 0) {
            return true;
        }
        return c < 0 ? containsKey(node.left, product) : containsKey(node.right, product);
    }

    private Node delete(Node node, Product product) {
        if (node == null) {
            return null;
        }
        int c = compare(product, node.product);
        if (c < 0) {
            node.left = delete(node.left, product);
        } else if (c > 0) {
            node.right = delete(node.right, product);
        } else {
            // case 1: leaf, or case 2: only a right child
            if (node.left == null) {
                return node.right;
            }
            // case 2: only a left child
            if (node.right == null) {
                return node.left;
            }
            // case 3: two children - replace with the inorder successor (min of right subtree)
            Node successor = minNode(node.right);
            node.product = successor.product;
            node.right = delete(node.right, successor.product);
        }
        return node;
    }

    private Node minNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    // -------------------------------------------------------------- searches

    /** All products whose price equals the given price (equal prices may sit on both sides). */
    public Product[] searchPrice(int price) {
        Collector collector = new Collector();
        searchPrice(root, price, collector);
        return collector.toArray();
    }

    private void searchPrice(Node node, int price, Collector collector) {
        if (node == null) {
            return;
        }
        int p = node.product.getPrice();
        if (p == price) {
            // inorder, so equal-price matches come back in product-ID order
            searchPrice(node.left, price, collector);
            collector.add(node.product);
            searchPrice(node.right, price, collector);
        } else if (price < p) {
            searchPrice(node.left, price, collector);
        } else {
            searchPrice(node.right, price, collector);
        }
    }

    /** All products with minPrice <= price <= maxPrice, in ascending order. */
    public Product[] searchRange(int minPrice, int maxPrice) {
        if (minPrice < 0) {
            throw new IllegalArgumentException("minimum price may not be negative");
        }
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("minimum price is greater than maximum price");
        }
        Collector collector = new Collector();
        searchRange(root, minPrice, maxPrice, collector);
        return collector.toArray();
    }

    private void searchRange(Node node, int minPrice, int maxPrice, Collector collector) {
        if (node == null) {
            return;
        }
        int p = node.product.getPrice();
        // left subtree only holds prices <= p, right subtree only prices >= p,
        // so a whole side can be skipped when it cannot contain anything in range.
        if (p >= minPrice) {
            searchRange(node.left, minPrice, maxPrice, collector);
        }
        if (p >= minPrice && p <= maxPrice) {
            collector.add(node.product);
        }
        if (p <= maxPrice) {
            searchRange(node.right, minPrice, maxPrice, collector);
        }
    }

    /**
     * Product closest to the budget. Equally close products are broken by lower
     * price first, then lower product ID.
     */
    public Product findClosest(int budget) {
        if (budget < 0) {
            throw new IllegalArgumentException("budget may not be negative");
        }
        Best best = new Best();
        findClosest(root, budget, best);
        return best.product;
    }

    private void findClosest(Node node, int budget, Best best) {
        if (node == null) {
            return;
        }
        int p = node.product.getPrice();
        int distance = Math.abs(p - budget);
        if (isBetter(node.product, distance, best.product, best.distance)) {
            best.product = node.product;
            best.distance = distance;
        }
        if (budget < p) {
            findClosest(node.left, budget, best);
            // the right subtree cannot start below p, so it can only tie or lose
            if (best.distance >= p - budget) {
                findClosest(node.right, budget, best);
            }
        } else if (budget > p) {
            findClosest(node.right, budget, best);
            if (best.distance >= budget - p) {
                findClosest(node.left, budget, best);
            }
        } else {
            // exact hit: equal prices can be split over both sides, so check both
            findClosest(node.left, budget, best);
            findClosest(node.right, budget, best);
        }
    }

    private static boolean isBetter(Product candidate, int candidateDistance, Product current, int currentDistance) {
        if (current == null) {
            return true;
        }
        if (candidateDistance != currentDistance) {
            return candidateDistance < currentDistance;
        }
        if (candidate.getPrice() != current.getPrice()) {
            return candidate.getPrice() < current.getPrice();
        }
        return candidate.getProductId() < current.getProductId();
    }

    // ------------------------------------------------------------------ top-K

    /** The K cheapest products, cheapest first; fewer if the catalog is smaller. */
    public Product[] topKCheapest(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("K must be a positive whole number");
        }
        Collector collector = new Collector(Math.min(k, size));
        collectCheapest(root, k, collector);
        return collector.toArray();
    }

    private void collectCheapest(Node node, int k, Collector collector) {
        if (node == null || collector.count == k) {
            return;
        }
        collectCheapest(node.left, k, collector);
        if (collector.count == k) {
            return;
        }
        collector.add(node.product);
        collectCheapest(node.right, k, collector);
    }

    /** The K most expensive products, most expensive first; fewer if the catalog is smaller. */
    public Product[] topKExpensive(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("K must be a positive whole number");
        }
        Collector collector = new Collector(Math.min(k, size));
        collectMostExpensive(root, k, collector);
        return collector.toArray();
    }

    private void collectMostExpensive(Node node, int k, Collector collector) {
        if (node == null || collector.count == k) {
            return;
        }
        collectMostExpensive(node.right, k, collector);
        if (collector.count == k) {
            return;
        }
        collector.add(node.product);
        collectMostExpensive(node.left, k, collector);
    }

    // -------------------------------------------------------------- traversal

    public Product[] inorder() {
        Collector collector = new Collector(size);
        inorder(root, collector);
        return collector.toArray();
    }

    private void inorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        inorder(node.left, collector);
        collector.add(node.product);
        inorder(node.right, collector);
    }

    /** Reverse inorder: highest price first (used by "browse descending"). */
    public Product[] descending() {
        Collector collector = new Collector(size);
        descending(root, collector);
        return collector.toArray();
    }

    private void descending(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        descending(node.right, collector);
        collector.add(node.product);
        descending(node.left, collector);
    }

    public Product[] preorder() {
        Collector collector = new Collector(size);
        preorder(root, collector);
        return collector.toArray();
    }

    private void preorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        collector.add(node.product);
        preorder(node.left, collector);
        preorder(node.right, collector);
    }

    public Product[] postorder() {
        Collector collector = new Collector(size);
        postorder(root, collector);
        return collector.toArray();
    }

    private void postorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        postorder(node.left, collector);
        postorder(node.right, collector);
        collector.add(node.product);
    }

    // ------------------------------------------------------------- statistics

    public Product findMin() {
        return root == null ? null : minNode(root).product;
    }

    public Product findMax() {
        Node current = root;
        if (current == null) {
            return null;
        }
        while (current.right != null) {
            current = current.right;
        }
        return current.product;
    }

    /** Height in levels: empty tree = 0, single node = 1. */
    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        int left = height(node.left);
        int right = height(node.right);
        return 1 + Math.max(left, right);
    }

    public int countLeaves() {
        return countLeaves(root);
    }

    private int countLeaves(Node node) {
        if (node == null) {
            return 0;
        }
        if (node.left == null && node.right == null) {
            return 1;
        }
        return countLeaves(node.left) + countLeaves(node.right);
    }

    // ---------------------------------------------------------------- display

    /** Tree structure with explicit branches: price/ID, name, and L or R for each child. */
    public void display() {
        System.out.println("  BST structure (key = price/ID, ordered by price then ID), " + size + " node(s):");
        if (root == null) {
            System.out.println("    (empty tree)");
            return;
        }
        System.out.println("    " + label(root) + "   [root]");
        displayNode(root, "", false, true);
    }

    private String label(Node node) {
        return node.product.getPrice() + "/" + node.product.getProductId()
                + "  " + node.product.getName()
                + (node.product.getStock() == 0 ? "  [OUT OF STOCK]" : "");
    }

    private void displayNode(Node node, String prefix, boolean isLeft, boolean isRoot) {
        if (node == null) {
            return;
        }
        if (!isRoot) {
            System.out.println("    " + prefix + (isLeft ? "|-- L " : "`-- R ") + label(node));
        }
        String childPrefix = isRoot ? "" : prefix + (isLeft ? "|   " : "    ");
        if (node.left != null) {
            displayNode(node.left, childPrefix, true, false);
        }
        if (node.right != null) {
            displayNode(node.right, childPrefix, false, false);
        }
    }
}

