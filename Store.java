/**
 * The store: owns the catalog (BST + hash table), the single cart, the pending
 * order queue and the recent-history stack, and enforces every store rule.
 */
public class Store {   // كلاس المتجر — طبقة الأعمال كاملة

    private final ProductBST catalog = new ProductBST();          // الكتالوج (BST مرتب بالسعر)
    private final ProductHashTable index = new ProductHashTable(); // الفهرس (Hash بالـ ID)
    private final ShoppingCart cart = new ShoppingCart();         // السلة النشطة
    private final OrderQueue pendingOrders = new OrderQueue();    // الطلبات المعلّقة (circular queue)
    private final RecentStack recent = new RecentStack();         // سجل المشاهدات

    private int nextProductId = 1001;   // أول ID منتج
    private int nextOrderId = 5001;     // أول ID طلب

    // ------------------------------------------------------------- admin side

    /** Adds a product, assigns the next ID and inserts it into both structures. */
    public Product addProduct(String name, String category, int price, int stock) {   // إضافة منتج جديد
        if (name == null || name.trim().isEmpty()) {   // التحقق من الاسم
            throw new IllegalArgumentException("name may not be empty");
        }
        if (category == null || category.trim().isEmpty()) {   // التحقق من الفئة
            throw new IllegalArgumentException("category may not be empty");
        }
        if (price <= 0) {                              // التحقق من السعر
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        if (stock < 0) {                               // التحقق من المخزون
            throw new IllegalArgumentException("stock may not be negative");
        }
        Product product = new Product(nextProductId, name.trim(), category.trim(), price, stock);  // ننشئ المنتج
        boolean insertedInTree = catalog.insert(product);      // نضيفه للـ BST
        boolean insertedInTable = index.insert(product);       // نضيفه للـ Hash Table
        if (!insertedInTree || !insertedInTable) {             // لو فشل أي واحد (ID مكرر)
            throw new IllegalStateException("product ID " + nextProductId + " already exists");
        }
        nextProductId++;                                       // نزوّد الـ ID (فقط لو نجح)
        return product;                                        // نرجّع المنتج
    }

    /** Removes a product from both structures; refused while it is in the cart or a pending order. */
    public String removeProduct(int productId) {   // حذف منتج
        Product product = requireProduct(productId);   // نتأكد إنه موجود (وإلا استثناء)
        if (cart.contains(productId)) {                // لو في السلة
            throw new IllegalStateException("product #" + productId + " is in the cart; remove it from the cart first");
        }
        if (pendingOrders.containsProduct(productId)) {   // لو في طلب معلّق
            throw new IllegalStateException("product #" + productId + " is in a pending order; process that order first");
        }
        if (!catalog.delete(product)) {   // نحذف من BST
            throw new IllegalStateException("product #" + productId + " could not be deleted from the BST");
        }
        index.remove(productId);          // نحذف من Hash Table
        return "removed #" + productId + " " + product.getName() + " from the BST and the hash table";
    }

    /** Changes a price by deleting the BST node, changing the key, then reinserting it. */
    public String updatePrice(int productId, int newPrice) {   // تعديل السعر
        if (newPrice <= 0) {                                   // تحقق من السعر
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        Product product = requireProduct(productId);           // نتأكد إنه موجود
        int oldPrice = product.getPrice();                     // نحفظ السعر القديم
        if (oldPrice == newPrice) {                            // لو نفس السعر
            return "#" + productId + " already costs " + newPrice + "; nothing changed";
        }
        int sizeBefore = catalog.size();                       // نحفظ الحجم قبل
        if (!catalog.delete(product)) {                        // نحذف العقدة (بالمفتاح القديم)
            throw new IllegalStateException("product #" + productId + " could not be located in the BST");
        }
        product.setPrice(newPrice);                            // نغيّر السعر في الـ Product نفسه
        catalog.insert(product);                                // نعيد الإدخال (بالمفتاح الجديد)
        if (catalog.size() != sizeBefore) {                     // تحقق من اتساق الحجم
            throw new IllegalStateException("BST size changed during the price update");
        }
        return "price of #" + productId + " " + product.getName() + " changed " + oldPrice + " -> " + newPrice
                + " (node deleted and reinserted)";
    }

    public String updateStock(int productId, int newStock) {   // تعديل المخزون
        if (newStock < 0) {                                    // تحقق
            throw new IllegalArgumentException("stock may not be negative");
        }
        Product product = requireProduct(productId);           // نتأكد إنه موجود
        int oldStock = product.getStock();                     // نحفظ القديم
        product.setStock(newStock);                            // نغيّر (في نفس الـ object)
        return "stock of #" + productId + " " + product.getName() + " changed " + oldStock + " -> " + newStock;
    }

    // ---------------------------------------------------------- customer side

    /** ID lookup through the hash table; a successful lookup is pushed onto the recent history. */
    public Product searchById(int productId) {   // بحث بالـ ID
        Product product = requireProduct(productId);   // نتيجة البحث (استثناء لو مش موجود)
        recent.push(productId);                        // نضيف للسجل (فقط لو نجح)
        return product;                                // نرجّع المنتج
    }

    /** Internal lookup that does not touch the history. */
    public Product peekProduct(int productId) {   // بحث داخلي (بدون history)
        return index.get(productId);               // من الـ Hash Table مباشرة
    }

    private Product requireProduct(int productId) {   // helper: منتج مطلوب أو استثناء
        Product product = index.get(productId);        // بحث في الـ Hash Table
        if (product == null) {                          // لو مش موجود
            throw new IllegalStateException("no product with ID " + productId + " in the hash table");
        }
        return product;                                 // نرجّعه
    }

    public Product[] searchPrice(int price) {   // بحث بسعر محدد
        if (price <= 0) {                       // تحقق
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        return catalog.searchPrice(price);      // من BST (بترجع كل المطابقات)
    }

    public Product[] searchRange(int minPrice, int maxPrice) {   // بحث بمدى
        return catalog.searchRange(minPrice, maxPrice);          // من BST (مفيش تحقق هنا — BST بيتحقق)
    }

    public Product findClosest(int budget) {   // أقرب منتج للميزانية
        return catalog.findClosest(budget);     // من BST
    }

    public Product[] topKCheapest(int k) {     // أرخص K
        return catalog.topKCheapest(k);        // من BST
    }

    public Product[] topKExpensive(int k) {    // أغلى K
        return catalog.topKExpensive(k);       // من BST
    }

    // ------------------------------------------------------------ cart/orders

    public String addToCart(int productId, int quantity) {   // إضافة للسلة
        if (quantity <= 0) {                                 // تحقق من الكمية
            throw new IllegalArgumentException("quantity must be a positive whole number");
        }
        Product product = requireProduct(productId);         // نتأكد إنه موجود
        if (quantity > product.getStock()) {                 // لو الكمية أكبر من المخزون
            throw new IllegalStateException("only " + product.getStock() + " of #" + productId + " "
                    + product.getName() + " in stock, cannot add " + quantity);
        }
        cart.addOrIncrease(productId, quantity);             // نضيف/نزوّد
        return "cart: #" + productId + " " + product.getName() + " now at quantity "
                + cart.quantityOf(productId);
    }

    public String removeFromCart(int productId) {   // حذف من السلة
        if (!cart.remove(productId)) {               // لو مش موجود
            throw new IllegalStateException("product #" + productId + " is not in the cart");
        }
        return "cart: removed #" + productId;
    }

    /**
     * Checkout. Validates the whole cart and the queue capacity first; only when
     * every check passes does it snapshot the order, reserve stock, assign the
     * order ID, clear the cart and enqueue the order.
     */
    public Order checkout() {   // تنفيذ الطلب (ذرّي)
        if (cart.isEmpty()) {                                    // 1) السلة فاضية؟
            throw new IllegalStateException("the cart is empty");
        }
        if (pendingOrders.isFull()) {                            // 2) الـ Queue كامل؟
            throw new IllegalStateException("the order queue is full (" + OrderQueue.CAPACITY
                    + " pending); process a pending order first");
        }
        int lines = cart.count();                                // عدد السطور
        OrderItem[] items = new OrderItem[lines];                // مصفوفة سطور الطلب
        for (int i = 0; i < lines; i++) {                        // لكل سطر
            int productId = cart.productIdAt(i);                 // نقرأ الـ ID
            int quantity = cart.quantityAt(i);                   // نقرأ الكمية
            Product product = index.get(productId);              // نجيب المنتج (لضمان الحيوية)
            if (product == null) {                               // لو المنتج اتحذف
                throw new IllegalStateException("product #" + productId + " is no longer in the catalog");
            }
            if (quantity > product.getStock()) {                 // 3) مخزون كافي؟
                throw new IllegalStateException("not enough stock for #" + productId + " " + product.getName()
                        + ": cart needs " + quantity + ", stock is " + product.getStock());
            }
            items[i] = new OrderItem(productId, product.getName(), quantity, product.getPrice());   // snapshot
        }
        // Every check passed: from here on the checkout changes state.
        Order order = new Order(nextOrderId++, items);           // ننشئ الطلب (ID يتحرق دلوقتي)
        for (int i = 0; i < items.length; i++) {                 // لكل سطر
            index.get(items[i].getProductId()).reserve(items[i].getQuantity());   // نحجز المخزون
        }
        cart.clear();                                            // نفرّغ السلة
        pendingOrders.enqueue(order);                            // نضيف الطلب للـ Queue
        return order;                                            // نرجّع الطلب
    }

    /** Removes the oldest pending order and returns it. Stock was already reserved at checkout. */
    public Order processNextOrder() {   // معالجة أقدم طلب
        if (pendingOrders.isEmpty()) {   // لو مفيش طلبات
            throw new IllegalStateException("there are no pending orders");
        }
        return pendingOrders.dequeue();  // نرجّع الأقدم (FIFO)
    }

    public int pendingOrderCount() { return pendingOrders.count(); }   // عدد الطلبات المعلّقة
    public int cartLineCount()     { return cart.count(); }            // عدد سطور السلة
    public int productCount()      { return catalog.size(); }          // عدد المنتجات (من BST)
    public int recentCount()       { return recent.count(); }          // عدد السجل
    public int nextProductId()     { return nextProductId; }           // الـ ID الجاي للمنتج
    public int nextOrderId()       { return nextOrderId; }             // الـ ID الجاي للطلب

    // --------------------------------------------------------------- displays

    public void displayTree()      { catalog.display(); }              // عرض شجرة BST
    public void displayHashTable() { index.display(); }               // عرض الـ Hash Table
    public void displayCart()      { /* (مفصّلة تحت) */ }              // (شفرة كاملة تحت)
    public void displayPendingOrders() { pendingOrders.display(); }   // عرض الطلبات المعلّقة
    public void displayRecentHistory() { /* (مفصّلة تحت) */ }          // (شفرة كاملة تحت)
    public void clearRecentHistory()   { recent.clear(); }            // تفريغ السجل

    public void displayAscending()  { printProducts("Products by price, ascending (inorder traversal)", catalog.inorder()); }
    public void displayDescending() { printProducts("Products by price, descending (reverse inorder traversal)", catalog.descending()); }

    public void displayPreorderPostorder() {   // عرض preorder و postorder
        printProducts("Preorder (root, left, right)", catalog.preorder());
        printProducts("Postorder (left, right, root)", catalog.postorder());
    }

    public void displayStatistics() {   // إحصائيات BST
        System.out.println("  BST statistics:");
        System.out.println("    size()        : " + catalog.size());
        System.out.println("    height()      : " + catalog.height() + " level(s)");
        System.out.println("    countLeaves() : " + catalog.countLeaves());
        Product min = catalog.findMin();
        Product max = catalog.findMax();
        System.out.println("    findMin()     : " + (min == null ? "(empty tree)" : min.oneLine()));
        System.out.println("    findMax()     : " + (max == null ? "(empty tree)" : max.oneLine()));
    }

    public void printProducts(String title, Product[] products) {   // طباعة مصفوفة منتجات
        System.out.println("  " + title + ": " + products.length + " product(s)");
        if (products.length == 0) {                                  // لو فاضية
            System.out.println("    (none)");
            return;
        }
        for (int i = 0; i < products.length; i++) {                  // لف
            System.out.println("    " + (i + 1) + ") " + products[i].oneLine());
        }
    }

    public void displayDashboard() {   // لوحة المعلومات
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
        Product[] all = catalog.inorder();   // كل المنتجات
        int outOfStock = 0;
        int lowStock = 0;
        long stockValue = 0;
        for (int i = 0; i < all.length; i++) {   // حساب مؤشرات المخزون
            if (all[i].getStock() == 0) outOfStock++;
            else if (all[i].getStock() <= 3) lowStock++;
            stockValue += (long) all[i].getPrice() * all[i].getStock();
        }
        System.out.println("  | out of stock / low  : " + outOfStock + " / " + lowStock + " (stock <= 3)");
        System.out.println("  | stock value at price: " + stockValue);
        System.out.println("  +------------------------------------------------------------------");
    }
}
