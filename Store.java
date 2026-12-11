/**
 * The store: owns the catalog (BST + hash table), the single cart, the pending
 * order queue and the recent-history stack, and enforces every store rule.
 *
 * Methods that succeed return a short message; methods that refuse an operation
 * throw IllegalStateException or IllegalArgumentException with the reason, and
 * change nothing before throwing.
 */
public class Store {

    private final ProductBST catalog = new ProductBST();
    private final ProductHashTable index = new ProductHashTable();
    private final ShoppingCart cart = new ShoppingCart();
    private final OrderQueue pendingOrders = new OrderQueue();
    private final RecentStack recent = new RecentStack();

    private int nextProductId = 1001;
    private int nextOrderId = 5001;

    // ------------------------------------------------------------- admin side

    /** Adds a product, assigns the next ID and inserts it into both structures. */
    public Product addProduct(String name, String category, int price, int stock) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name may not be empty");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("category may not be empty");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("stock may not be negative");
        }
        Product product = new Product(nextProductId, name.trim(), category.trim(), price, stock);
        boolean insertedInTree = catalog.insert(product);
        boolean insertedInTable = index.insert(product);
        if (!insertedInTree || !insertedInTable) {
            throw new IllegalStateException("product ID " + nextProductId + " already exists");
        }
        nextProductId++;
        return product;
    }

    /** Removes a product from both structures; refused while it is in the cart or a pending order. */
    public String removeProduct(int productId) {
        Product product = requireProduct(productId);
        if (cart.contains(productId)) {
            throw new IllegalStateException("product #" + productId + " is in the cart; remove it from the cart first");
        }
        if (pendingOrders.containsProduct(productId)) {
            throw new IllegalStateException("product #" + productId + " is in a pending order; process that order first");
        }
        if (!catalog.delete(product)) {
            throw new IllegalStateException("product #" + productId + " could not be deleted from the BST");
        }
        index.remove(productId);
        return "removed #" + productId + " " + product.getName() + " from the BST and the hash table";
    }

    /** Changes a price by deleting the BST node, changing the key, then reinserting it. */
    public String updatePrice(int productId, int newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        Product product = requireProduct(productId);
        int oldPrice = product.getPrice();
        if (oldPrice == newPrice) {
            return "#" + productId + " already costs " + newPrice + "; nothing changed";
        }
        int sizeBefore = catalog.size();
        if (!catalog.delete(product)) {
            throw new IllegalStateException("product #" + productId + " could not be located in the BST");
        }
        product.setPrice(newPrice);
        catalog.insert(product);
        if (catalog.size() != sizeBefore) {
            throw new IllegalStateException("BST size changed during the price update");
        }
        return "price of #" + productId + " " + product.getName() + " changed " + oldPrice + " -> " + newPrice
                + " (node deleted and reinserted)";
    }

    public String updateStock(int productId, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("stock may not be negative");
        }
        Product product = requireProduct(productId);
        int oldStock = product.getStock();
        product.setStock(newStock);
        return "stock of #" + productId + " " + product.getName() + " changed " + oldStock + " -> " + newStock;
    }

    // ---------------------------------------------------------- customer side

    /** ID lookup through the hash table; a successful lookup is pushed onto the recent history. */
    public Product searchById(int productId) {
        Product product = requireProduct(productId);
        recent.push(productId);
        return product;
    }

    /** Internal lookup that does not touch the history. */
    public Product peekProduct(int productId) {
        return index.get(productId);
    }

    private Product requireProduct(int productId) {
        Product product = index.get(productId);
        if (product == null) {
            throw new IllegalStateException("no product with ID " + productId + " in the hash table");
        }
        return product;
    }

    public Product[] searchPrice(int price) {
        if (price <= 0) {
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        return catalog.searchPrice(price);
    }

    public Product[] searchRange(int minPrice, int maxPrice) {
        return catalog.searchRange(minPrice, maxPrice);
    }

    public Product findClosest(int budget) {
        return catalog.findClosest(budget);
    }

    public Product[] topKCheapest(int k) {
        return catalog.topKCheapest(k);
    }

    public Product[] topKExpensive(int k) {
        return catalog.topKExpensive(k);
    }

    // ------------------------------------------------------------ cart/orders

    public String addToCart(int productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be a positive whole number");
        }
        Product product = requireProduct(productId);
        if (quantity > product.getStock()) {
            throw new IllegalStateException("only " + product.getStock() + " of #" + productId + " "
                    + product.getName() + " in stock, cannot add " + quantity);
        }
        cart.addOrIncrease(productId, quantity);
        return "cart: #" + productId + " " + product.getName() + " now at quantity "
                + cart.quantityOf(productId);
    }

    public String removeFromCart(int productId) {
        if (!cart.remove(productId)) {
            throw new IllegalStateException("product #" + productId + " is not in the cart");
        }
        return "cart: removed #" + productId;
    }

    /**
     * Checkout. Validates the whole cart and the queue capacity first; only when
     * every check passes does it snapshot the order, reserve stock, assign the
     * order ID, clear the cart and enqueue the order.
     */
    public Order checkout() {
        if (cart.isEmpty()) {
            throw new IllegalStateException("the cart is empty");
        }
        if (pendingOrders.isFull()) {
            throw new IllegalStateException("the order queue is full (" + OrderQueue.CAPACITY
                    + " pending); process a pending order first");
        }
        int lines = cart.count();
        OrderItem[] items = new OrderItem[lines];
        for (int i = 0; i < lines; i++) {
            int productId = cart.productIdAt(i);
            int quantity = cart.quantityAt(i);
            Product product = index.get(productId);
            if (product == null) {
                throw new IllegalStateException("product #" + productId + " is no longer in the catalog");
            }
            if (quantity > product.getStock()) {
                throw new IllegalStateException("not enough stock for #" + productId + " " + product.getName()
                        + ": cart needs " + quantity + ", stock is " + product.getStock());
            }
            items[i] = new OrderItem(productId, product.getName(), quantity, product.getPrice());
        }
        // Every check passed: from here on the checkout changes state.
        Order order = new Order(nextOrderId++, items);
        for (int i = 0; i < items.length; i++) {
            index.get(items[i].getProductId()).reserve(items[i].getQuantity());
        }
        cart.clear();
        pendingOrders.enqueue(order);
        return order;
    }

    /** Removes the oldest pending order and returns it. Stock was already reserved at checkout. */
    public Order processNextOrder() {
        if (pendingOrders.isEmpty()) {
            throw new IllegalStateException("there are no pending orders");
        }
        return pendingOrders.dequeue();
    }

    public int pendingOrderCount() {
        return pendingOrders.count();
    }

    public int cartLineCount() {
        return cart.count();
    }

    public int productCount() {
        return catalog.size();
    }

    public int recentCount() {
        return recent.count();
    }

    public int nextProductId() {
        return nextProductId;
    }

    public int nextOrderId() {
        return nextOrderId;
    }

    // --------------------------------------------------------------- displays

    public void displayTree() {
        catalog.display();
    }

    public void displayHashTable() {
        index.display();
    }

    public void displayCart() {
        System.out.println("  Cart (linked list): " + cart.count() + " line(s), "
                + cart.totalQuantity() + " item(s)");
        if (cart.isEmpty()) {
            System.out.println("    (cart is empty)");
            return;
        }
        int total = 0;
        for (int i = 0; i < cart.count(); i++) {
            int productId = cart.productIdAt(i);
            int quantity = cart.quantityAt(i);
            Product product = index.get(productId);
            int unitPrice = (product == null) ? 0 : product.getPrice();
            int lineTotal = unitPrice * quantity;
            total += lineTotal;
            System.out.printf("    #%d  %-14s %2d x %5d = %7d%n",
                    productId, (product == null ? "(deleted)" : product.getName()), quantity, unitPrice, lineTotal);
        }
        System.out.println("    cart value: " + total);
    }

    public void displayPendingOrders() {
        pendingOrders.display();
    }

    public void displayRecentHistory() {
        int[] ids = recent.toArray();
        Product[] live = new Product[ids.length];
        int shown = 0;
        for (int i = 0; i < ids.length; i++) {
            Product product = index.get(ids[i]);
            if (product != null) {
                live[shown++] = product;   // deleted products are skipped
            }
        }
        System.out.println("  Recently viewed (stack, capacity " + RecentStack.CAPACITY + "): "
                + ids.length + " stored, " + shown + " shown, most recent first");
        if (ids.length == 0) {
            System.out.println("    (history is empty)");
            return;
        }
        if (shown == 0) {
            System.out.println("    (every entry refers to a product that has since been deleted)");
            return;
        }
        for (int i = 0; i < shown; i++) {
            System.out.println("    " + (i + 1) + ") " + live[i].oneLine());
        }
    }

    public void clearRecentHistory() {
        recent.clear();
    }

    public void displayAscending() {
        printProducts("Products by price, ascending (inorder traversal)", catalog.inorder());
    }

    public void displayDescending() {
        printProducts("Products by price, descending (reverse inorder traversal)", catalog.descending());
    }

    public void displayPreorderPostorder() {
        printProducts("Preorder (root, left, right)", catalog.preorder());
        printProducts("Postorder (left, right, root)", catalog.postorder());
    }

    public void displayStatistics() {
        System.out.println("  BST statistics:");
        System.out.println("    size()        : " + catalog.size());
        System.out.println("    height()      : " + catalog.height() + " level(s)");
        System.out.println("    countLeaves() : " + catalog.countLeaves());
        Product min = catalog.findMin();
        Product max = catalog.findMax();
        System.out.println("    findMin()     : " + (min == null ? "(empty tree)" : min.oneLine()));
        System.out.println("    findMax()     : " + (max == null ? "(empty tree)" : max.oneLine()));
    }

    public void printProducts(String title, Product[] products) {
        System.out.println("  " + title + ": " + products.length + " product(s)");
        if (products.length == 0) {
            System.out.println("    (none)");
            return;
        }
        for (int i = 0; i < products.length; i++) {
            System.out.println("    " + (i + 1) + ") " + products[i].oneLine());
        }
    }

    public void displayDashboard() {
        System.out.println("  +---------------------------- DASHBOARD ----------------------------");
        System.out.println("  | catalog size (BST)   : " + catalog.size());
        System.out.println("  | products (hash table): " + index.count() + " in " + index.bucketCount()
                + " buckets, longest chain " + index.longestChain());
        System.out.println("  | tree height / leaves: " + catalog.height() + " / " + catalog.countLeaves());
        Product min = catalog.findMin();
        Product max = catalog.findMax();
        System.out.println("  | cheapest / dearest  : " + (min == null ? "-" : "#" + min.getProductId() + " at " + min.getPrice())
                + " / " + (max == null ? "-" : "#" + max.getProductId() + " at " + max.getPrice()));
        System.out.println("  | cart lines / items  : " + cart.count() + " / " + cart.totalQuantity());
        System.out.println("  | pending orders      : " + pendingOrders.count() + " of " + OrderQueue.CAPACITY);
        System.out.println("  | recently viewed     : " + recent.count() + " of " + RecentStack.CAPACITY);
        System.out.println("  | next product ID     : " + nextProductId);
        System.out.println("  | next order ID       : " + nextOrderId);
        Product[] all = catalog.inorder();
        int outOfStock = 0;
        int lowStock = 0;
        long stockValue = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i].getStock() == 0) {
                outOfStock++;
            } else if (all[i].getStock() <= 3) {
                lowStock++;
            }
            stockValue += (long) all[i].getPrice() * all[i].getStock();
        }
        System.out.println("  | out of stock / low  : " + outOfStock + " / " + lowStock + " (stock <= 3)");
        System.out.println("  | stock value at price: " + stockValue);
        System.out.println("  +------------------------------------------------------------------");
    }
}

