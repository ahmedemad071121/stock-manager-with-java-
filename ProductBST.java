/**
 * Binary search tree for the product catalog.
 * Key: price first, then product ID as the second key (smaller ID goes left).
 * Height is measured in levels: an empty tree has height 0, one node has 1.
 */
public class ProductBST {   // شجرة البحث الثنائية للكتالوج

    /** A tree node: product reference plus left/right references. */
    private static final class Node {   // عقدة الشجرة (private static)
        private Product product;        // مرجع للمنتج
        private Node left;              // الطفل الشمال
        private Node right;             // الطفل اليمين

        Node(Product product) {         // constructor
            this.product = product;     // (left و right بيبدأوا null تلقائيًا)
        }
    }

    /** Small growable array helper (no built-in collections are used anywhere). */
    private static final class Collector {   // مصفوفة نامية — بدل ArrayList
        private Product[] items;             // المصفوفة الداخلية
        private int count;                   // عدد العناصر الحالية

        Collector() {                        // constructor افتراضي
            this(8);                         // سعة ابتدائية = 8
        }

        Collector(int initialCapacity) {     // constructor بسعة مخصّصة
            items = new Product[Math.max(1, initialCapacity)];   // سعة >= 1
        }

        void add(Product product) {          // إضافة عنصر
            if (count == items.length) {     // لو المصفوفة اتملت
                Product[] bigger = new Product[items.length * 2];   // ضعف الحجم
                System.arraycopy(items, 0, bigger, 0, items.length);   // نسخ
                items = bigger;              // نستبدل المرجع
            }
            items[count++] = product;        // نخزّن العنصر ونزوّد العداد
        }

        Product[] toArray() {                // نحوّل لمصفوفة بحجم مضبوط
            Product[] out = new Product[count];
            System.arraycopy(items, 0, out, 0, count);
            return out;
        }
    }

    /** Best candidate so far for findClosest(). */
    private static final class Best {   // أفضل مرشح لحد الآن
        private Product product;         // المنتج
        private int distance = Integer.MAX_VALUE;   // المسافة (تبدأ باللانهاية)
    }

    private Node root;   // جذر الشجرة
    private int size;    // عدد العقد

    // ------------------------------------------------------------------ size

    public int size() {          // getter للحجم
        return size;
    }

    public boolean isEmpty() {   // هل الشجرة فاضية؟
        return root == null;
    }

    /** Compare two products by price, then by product ID. */
    private static int compare(Product a, Product b) {   // دالة المقارنة
        if (a.getPrice() != b.getPrice()) {              // لو الأسعار مختلفة
            return Integer.compare(a.getPrice(), b.getPrice());   // نقارن بالسعر
        }
        return Integer.compare(a.getProductId(), b.getProductId());   // لو متساوية → بالـ ID
    }

    // ---------------------------------------------------------------- insert

    /** Inserts a product. Returns false when a product with the same ID is already present. */
    public boolean insert(Product product) {   // إضافة منتج
        if (product == null) {                 // حماية من null
            throw new IllegalArgumentException("cannot insert a null product");
        }
        if (containsProductId(root, product.getProductId())) {   // لو الـ ID موجود
            return false;                                        // نرفض
        }
        root = insert(root, product);   // الإدراج الفعلي
        size++;                          // نزوّد العدد
        return true;                     // نجح
    }

    private Node insert(Node node, Product product) {   // إدراج تكراري
        if (node == null) {                             // وصلنا لمكان فاضي
            return new Node(product);                   // نعمل عقدة جديدة
        }
        if (compare(product, node.product) < 0) {       // لو أصغر
            node.left = insert(node.left, product);     // نروح شمال
        } else {                                         // لو أكبر أو متساوي
            node.right = insert(node.right, product);   // نروح يمين
        }
        return node;                                     // نرجّع نفس العقدة
    }

    private boolean containsProductId(Node node, int productId) {   // البحث عن ID
        if (node == null) {                                          // وصلنا للنهاية
            return false;
        }
        if (node.product.getProductId() == productId) {              // لو لقيناه
            return true;
        }
        return containsProductId(node.left, productId)               // دور شمال
                || containsProductId(node.right, productId);          // أو يمين
    }

    // ---------------------------------------------------------------- delete

    /**
     * Deletes the node that holds this product (matched on price + ID, i.e. the
     * current key). Handles the leaf, one-child and two-child cases.
     */
    public boolean delete(Product product) {   // حذف منتج
        if (product == null || root == null) {  // حماية
            return false;
        }
        if (!containsKey(root, product)) {      // لو مش موجود
            return false;                        // فشل
        }
        root = delete(root, product);            // الحذف الفعلي
        size--;                                  // نقّل العدد
        return true;                             // نجح
    }

    private boolean containsKey(Node node, Product product) {   // البحث بمفتاح كامل
        if (node == null) {
            return false;
        }
        int c = compare(product, node.product);
        if (c == 0) {                                            // لو لقيناه
            return true;
        }
        return c < 0 ? containsKey(node.left, product) : containsKey(node.right, product);
    }

    private Node delete(Node node, Product product) {   // الحذف الفعلي (3 حالات)
        if (node == null) {
            return null;
        }
        int c = compare(product, node.product);
        if (c < 0) {                                     // نروح شمال
            node.left = delete(node.left, product);
        } else if (c > 0) {                              // نروح يمين
            node.right = delete(node.right, product);
        } else {
            // الحالة 1: leaf أو الحالة 2: عنده طفل يمين فقط
            if (node.left == null) {
                return node.right;
            }
            // الحالة 2: عنده طفل شمال فقط
            if (node.right == null) {
                return node.left;
            }
            // الحالة 3: عنده طفلين — نستبدل بالـ inorder successor
            Node successor = minNode(node.right);
            node.product = successor.product;            // نستبدل المنتج
            node.right = delete(node.right, successor.product);   // نحذف الـ successor
        }
        return node;
    }

    private Node minNode(Node node) {   // أصغر عقدة في شجرة فرعية
        Node current = node;
        while (current.left != null) {   // نمشي شمال لحد الآخر
            current = current.left;
        }
        return current;
    }

    // -------------------------------------------------------------- searches

    /** All products whose price equals the given price (equal prices may sit on both sides). */
    public Product[] searchPrice(int price) {   // كل المنتجات بسعر معيّن
        Collector collector = new Collector();
        searchPrice(root, price, collector);
        return collector.toArray();
    }

    private void searchPrice(Node node, int price, Collector collector) {
        if (node == null) {                       // النهاية
            return;
        }
        int p = node.product.getPrice();
        if (p == price) {                         // لو لقينا سعر مطابق
            searchPrice(node.left, price, collector);    // نفحص الشمال (لأن ممكن يكون فيه نفس السعر)
            collector.add(node.product);                  // نضيف العقدة الحالية
            searchPrice(node.right, price, collector);    // ونفحص اليمين
        } else if (price < p) {                   // لو السعر المطلوب أصغر
            searchPrice(node.left, price, collector);   // نروح شمال
        } else {                                   // لو أكبر
            searchPrice(node.right, price, collector);  // نروح يمين
        }
    }

    /** All products with minPrice <= price <= maxPrice, in ascending order. */
    public Product[] searchRange(int minPrice, int maxPrice) {   // منتجات في مدى
        if (minPrice < 0) {                                       // تحقق
            throw new IllegalArgumentException("minimum price may not be negative");
        }
        if (minPrice > maxPrice) {                                // تحقق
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
        if (p >= minPrice) {                                     // لو ممكن يكون في الشمال
            searchRange(node.left, minPrice, maxPrice, collector);
        }
        if (p >= minPrice && p <= maxPrice) {                     // لو العقدة نفسها في المدى
            collector.add(node.product);
        }
        if (p <= maxPrice) {                                     // لو ممكن يكون في اليمين
            searchRange(node.right, minPrice, maxPrice, collector);
        }
    }

    /**
     * Product closest to the budget. Equally close products are broken by lower
     * price first, then lower product ID.
     */
    public Product findClosest(int budget) {   // أقرب منتج للميزانية
        if (budget < 0) {                      // تحقق
            throw new IllegalArgumentException("budget may not be negative");
        }
        Best best = new Best();
        findClosest(root, budget, best);
        return best.product;                   // ممكن يكون null لو الشجرة فاضية
    }

    private void findClosest(Node node, int budget, Best best) {
        if (node == null) {
            return;
        }
        int p = node.product.getPrice();
        int distance = Math.abs(p - budget);
        if (isBetter(node.product, distance, best.product, best.distance)) {
            best.product = node.product;       // نحدّث الأفضل
            best.distance = distance;
        }
        if (budget < p) {
            findClosest(node.left, budget, best);           // نروح شمال
            // اليمين مش هيبدأ تحت p، فممكن يساوي أو يخسر
            if (best.distance >= p - budget) {
                findClosest(node.right, budget, best);
            }
        } else if (budget > p) {
            findClosest(node.right, budget, best);          // نروح يمين
            if (best.distance >= budget - p) {
                findClosest(node.left, budget, best);
            }
        } else {                                            // تطابق تام
            findClosest(node.left, budget, best);           // نفحص الفرعين
            findClosest(node.right, budget, best);
        }
    }

    private static boolean isBetter(Product candidate, int candidateDistance, Product current, int currentDistance) {
        if (current == null) {                                 // مفيش مرشح حالي
            return true;
        }
        if (candidateDistance != currentDistance) {            // الأقرب أولًا
            return candidateDistance < currentDistance;
        }
        if (candidate.getPrice() != current.getPrice()) {      // تساوي المسافة → السعر الأقل
            return candidate.getPrice() < current.getPrice();
        }
        return candidate.getProductId() < current.getProductId();   // تساوي السعر → الـ ID الأقل
    }

    // ------------------------------------------------------------------ top-K

    /** The K cheapest products, cheapest first; fewer if the catalog is smaller. */
    public Product[] topKCheapest(int k) {   // أرخص K
        if (k <= 0) {
            throw new IllegalArgumentException("K must be a positive whole number");
        }
        Collector collector = new Collector(Math.min(k, size));
        collectCheapest(root, k, collector);
        return collector.toArray();
    }

    private void collectCheapest(Node node, int k, Collector collector) {
        if (node == null || collector.count == k) {   // وقفنا: فاضي أو وصلنا K
            return;
        }
        collectCheapest(node.left, k, collector);     // يسار الأول (inorder)
        if (collector.count == k) {
            return;
        }
        collector.add(node.product);                  // نضيف
        collectCheapest(node.right, k, collector);    // يمين
    }

    /** The K most expensive products, most expensive first; fewer if the catalog is smaller. */
    public Product[] topKExpensive(int k) {   // أغلى K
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
        collectMostExpensive(node.right, k, collector);   // يمين الأول (reverse inorder)
        if (collector.count == k) {
            return;
        }
        collector.add(node.product);
        collectMostExpensive(node.left, k, collector);
    }

    // -------------------------------------------------------------- traversal

    public Product[] inorder() {   // اجتياز تصاعدي
        Collector collector = new Collector(size);
        inorder(root, collector);
        return collector.toArray();
    }

    private void inorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        inorder(node.left, collector);   // شمال
        collector.add(node.product);     // الجذر
        inorder(node.right, collector);  // يمين
    }

    /** Reverse inorder: highest price first (used by "browse descending"). */
    public Product[] descending() {   // اجتياز تنازلي
        Collector collector = new Collector(size);
        descending(root, collector);
        return collector.toArray();
    }

    private void descending(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        descending(node.right, collector);   // يمين
        collector.add(node.product);
        descending(node.left, collector);    // شمال
    }

    public Product[] preorder() {   // اجتياز preorder
        Collector collector = new Collector(size);
        preorder(root, collector);
        return collector.toArray();
    }

    private void preorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        collector.add(node.product);     // الجذر
        preorder(node.left, collector);  // شمال
        preorder(node.right, collector); // يمين
    }

    public Product[] postorder() {   // اجتياز postorder
        Collector collector = new Collector(size);
        postorder(root, collector);
        return collector.toArray();
    }

    private void postorder(Node node, Collector collector) {
        if (node == null) {
            return;
        }
        postorder(node.left, collector);   // شمال
        postorder(node.right, collector);  // يمين
        collector.add(node.product);       // الجذر
    }

    // ------------------------------------------------------------- statistics

    public Product findMin() {   // الأصغر (الأرخص)
        return root == null ? null : minNode(root).product;
    }

    public Product findMax() {   // الأكبر (الأغلى)
        Node current = root;
        if (current == null) {
            return null;
        }
        while (current.right != null) {   // نمشي يمين لحد الآخر
            current = current.right;
        }
        return current.product;
    }

    /** Height in levels: empty tree = 0, single node = 1. */
    public int height() {   // ارتفاع الشجرة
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

    public int countLeaves() {   // عدد الأوراق
        return countLeaves(root);
    }

    private int countLeaves(Node node) {
        if (node == null) {
            return 0;
        }
        if (node.left == null && node.right == null) {   // ورقة
            return 1;
        }
        return countLeaves(node.left) + countLeaves(node.right);
    }

    // ---------------------------------------------------------------- display

    /** Tree structure with explicit branches: price/ID, name, and L or R for each child. */
    public void display() {   // عرض الشجرة نصيًا
        System.out.println("  BST structure (key = price/ID, ordered by price then ID), " + size + " node(s):");
        if (root == null) {
            System.out.println("    (empty tree)");
            return;
        }
        System.out.println("    " + label(root) + "   [root]");
        displayNode(root, "", false, true);
    }

    private String label(Node node) {   // تسمية العقدة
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
