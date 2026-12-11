/**
 * Small verification harness for the rules that a menu-driven session cannot
 * show directly: empty-tree behaviour, equal-price ordering, the three deletion
 * cases in isolation, tie rules, queue wrap-around and stack overflow.
 */
public class SelfCheck {   // كلاس مستقل للاختبار (مش داخل التطبيق)

    private static int checks;     // عدّاد إجمالي الفحوصات
    private static int failures;   // عدّاد الفحوصات اللي فشلت

    private static void check(boolean condition, String what) {   // دالة الفحص الأساسية
        checks++;                                    // زوّد عدّاد الفحوصات
        if (condition) {                             // لو الشرط صح
            System.out.println("  PASS  " + what);   // اطبع PASS
        } else {                                     // لو غلط
            failures++;                              // زوّد عدّاد الفشل
            System.out.println("  FAIL  " + what);   // اطبع FAIL
        }
    }

    private static Product product(int id, int price, int stock) {   // helper سريعة لإنشاء منتج
        return new Product(id, "P" + id, "Test", price, stock);      // الاسم = P+id، الفئة = Test
    }

    public static void main(String[] args) {   // نقطة دخول الـ Harness
        emptyTree();          // اختبارات الشجرة الفاضية
        equalPrices();        // اختبارات الأسعار المتساوية
        deletionCases();      // اختبارات حالات الحذف
        closestAndTopK();     // اختبارات closest و Top-K
        hashTable();          // اختبارات الـ Hash Table
        cartQueueStack();     // اختبارات السلة والـ Queue والـ Stack
        checkoutRollback();   // اختبارات الـ Checkout rollback

        System.out.println();   // سطر فاضي
        System.out.println("  " + (checks - failures) + " of " + checks + " checks passed");   // ملخص النتيجة
        if (failures > 0) {     // لو فيه فشل
            System.exit(1);     // اخرج بكود 1 (معناه فشل — مفيد في CI)
        }
    }

    private static void emptyTree() {   // ---------- اختبارات الشجرة الفاضية ----------
        System.out.println("Empty BST");   // عنوان القسم
        ProductBST tree = new ProductBST();   // شجرة جديدة (فاضية)
        check(tree.size() == 0, "size() is 0");                          // الحجم صفر
        check(tree.height() == 0, "height() is 0 (levels)");             // الارتفاع صفر (بالـ levels)
        check(tree.countLeaves() == 0, "countLeaves() is 0");            // عدد الأوراق صفر
        check(tree.findMin() == null, "findMin() returns null");         // الأصغر = null
        check(tree.findMax() == null, "findMax() returns null");         // الأكبر = null
        check(tree.searchPrice(10).length == 0, "searchPrice() returns no matches");   // بحث سعر على شجرة فاضية = لا شيء
        check(tree.searchRange(1, 100).length == 0, "searchRange() returns no matches");   // بحث مدى = لا شيء
        check(tree.topKCheapest(3).length == 0, "topKCheapest() returns no matches");     // Top-K = لا شيء
        check(tree.topKExpensive(3).length == 0, "topKExpensive() returns no matches");   // Top-K = لا شيء
        check(tree.findClosest(100) == null, "findClosest() returns null");   // closest = null
        tree.display();   // لازم ميعملش throw   // نعرض الشجرة الفاضية
        check(true, "display() on an empty tree does not throw");   // لو وصلنا هنا يبقى مفيش throw
    }

    private static void equalPrices() {   // ---------- اختبارات الأسعار المتساوية ----------
        System.out.println("Equal prices");
        ProductBST tree = new ProductBST();
        tree.insert(product(1003, 25, 1));   // نضيف منتج بسعر 25 و ID 1003
        tree.insert(product(1001, 25, 1));   // نضيف منتج بسعر 25 و ID 1001
        tree.insert(product(1002, 25, 1));   // نضيف منتج بسعر 25 و ID 1002
        Product[] matches = tree.searchPrice(25);   // نبحث عن كل اللي سعره 25
        check(matches.length == 3, "searchPrice(25) returns all 3 matches");   // لازم 3 نتايج
        check(matches[0].getProductId() == 1001 && matches[1].getProductId() == 1002
                && matches[2].getProductId() == 1003, "equal prices are ordered by product ID");   // مرتبين بالـ ID
        check(tree.size() == 3, "size() counts all 3");   // الحجم 3
        check(tree.height() == 3, "height() is 3 for this right-leaning run");   // الارتفاع 3 (لأن الإدخال متزايد)
        check(!tree.insert(product(1002, 25, 1)), "insert() refuses a duplicate product ID");   // مينفعش ID مكرر
    }

    private static void deletionCases() {   // ---------- اختبارات حالات الحذف ----------
        System.out.println("Deletion cases");
        ProductBST tree = new ProductBST();
        Product leaf = product(2, 20, 1);          // ورقة (ملهاش أطفال)
        Product oneChild = product(3, 30, 1);      // عنده طفل واحد
        Product twoChildren = product(4, 40, 1);   // عنده طفلين
        tree.insert(product(1, 10, 1));            // الجذر
        tree.insert(leaf);                         // نضيف الورقة
        tree.insert(oneChild);                     // نضيف اللي عنده طفل واحد
        tree.insert(twoChildren);                  // نضيف اللي عنده طفلين
        tree.insert(product(5, 50, 1));            // نضيف منتج تاني

        check(tree.delete(leaf) && tree.size() == 4, "leaf deleted, size 4");   // حذف ورقة
        check(tree.delete(oneChild) && tree.size() == 3, "one-child node deleted, size 3");   // حذف عقدة بطفل واحد
        check(tree.delete(twoChildren) && tree.size() == 2, "two-child node deleted, size 2");   // حذف عقدة بطفلين
        Product[] left = tree.inorder();   // نجيب الترتيب التصاعدي
        check(left.length == 2 && left[0].getProductId() == 1 && left[1].getProductId() == 5,
                "inorder still ascending after the three deletions");   // لازم يفضلوا 1 و 5 بالترتيب
        check(!tree.delete(product(99, 10, 1)), "deleting a product that is not in the tree returns false");   // حذف حاجة مش موجودة = false
    }

    private static void closestAndTopK() {   // ---------- اختبارات closest و Top-K ----------
        System.out.println("Closest and top-K");
        ProductBST tree = new ProductBST();
        Product cheap = product(7, 10, 1);      // رخيص (10)
        Product dear = product(8, 20, 1);       // غالي (20)
        Product middle = product(9, 15, 0);     // وسط (15) و out of stock
        tree.insert(cheap);
        tree.insert(dear);
        tree.insert(middle);

        check(tree.findClosest(15) == middle, "exact budget hit");                    // لو الميزانية = 15 → middle
        check(tree.findClosest(15).getProductId() == 9, "exact hit returns the right product");   // ID = 9
        check(tree.findClosest(12).getProductId() == 7, "tie 10 vs 15 at budget 12 picks the lower price");   // 12 → مسافة 2 للاتنين → يختار الأرخص
        check(tree.findClosest(100).getProductId() == 8, "budget above the catalog picks the dearest");   // 100 → الأغلى
        check(tree.topKCheapest(2).length == 2 && tree.topKCheapest(2)[0].getPrice() == 10,
                "topKCheapest(2) starts at the cheapest");   // أرخص 2 يبدأ بالـ 10
        check(tree.topKExpensive(1)[0].getProductId() == 8, "topKExpensive(1) returns the dearest");   // أغلى 1 = 8
        check(tree.topKCheapest(10).length == 3, "K larger than the catalog returns every product");   // K > الحجم = كلهم
    }

    private static void hashTable() {   // ---------- اختبارات الـ Hash Table ----------
        System.out.println("Hash table");
        ProductHashTable table = new ProductHashTable();
        check(table.bucketCount() == 11, "11 buckets");   // عدد الـ buckets = 11
        for (int i = 0; i < 12; i++) {                     // نضيف 12 منتج
            table.insert(product(1001 + i, 10 + i, 1));
        }
        check(table.count() == 12, "count() is 12 after 12 inserts");   // العدد = 12
        check(table.get(1005) != null && table.get(1005).getPrice() == 14, "get() returns the right product");   // get بيرجع الصح
        check(table.longestChain() >= 2, "colliding IDs share a bucket (separate chaining)");   // فيه تصادم (chain >= 2)
        check(table.remove(1005) != null && table.count() == 11, "remove() drops the entry and the count");   // الحذف شغال
        check(table.get(1005) == null, "the removed ID is gone");   // المحذوف مش موجود
        check(table.remove(1005) == null, "removing it twice returns null");   // حذف مرتين = null
    }

    private static void cartQueueStack() {   // ---------- اختبارات السلة، Queue، Stack ----------
        System.out.println("Cart, queue and stack");
        ShoppingCart cart = new ShoppingCart();
        cart.addOrIncrease(1, 2);   // نضيف منتج 1 بكمية 2
        cart.addOrIncrease(2, 1);   // نضيف منتج 2 بكمية 1
        cart.addOrIncrease(1, 3);   // نضيف تاني منتج 1 بكمية 3
        check(cart.count() == 2, "cart keeps one line per product");   // سطرين مش تلاتة (لأن 1 اتدمج)
        check(cart.quantityOf(1) == 5, "adding the same product increases its quantity");   // 2+3 = 5
        check(cart.totalQuantity() == 6, "total quantity is 6");   // 5+1 = 6
        check(cart.remove(1) && cart.count() == 1, "remove() drops a line");   // الحذف شغال

        OrderQueue queue = new OrderQueue();
        for (int i = 0; i < OrderQueue.CAPACITY; i++) {   // نملأ الـ queue لآخره
            queue.enqueue(new Order(5001 + i, new OrderItem[] {new OrderItem(1, "P1", 1, 10)}));
        }
        check(queue.isFull() && queue.count() == 5, "queue fills to capacity 5");   // اتملت لـ 5
        check(!queue.enqueue(new Order(5999, new OrderItem[] {new OrderItem(1, "P1", 1, 10)})),
                "a sixth order is refused");   // السادس يترفض
        check(queue.dequeue().getOrderId() == 5001, "dequeue returns the oldest order first");   // أول واحد اللي خرج = 5001
        check(queue.dequeue().getOrderId() == 5002, "FIFO order is preserved");   // اللي بعده = 5002
        check(queue.enqueue(new Order(5006, new OrderItem[] {new OrderItem(1, "P1", 1, 10)}))
                && queue.count() == 4, "the freed slots are reused (circular queue)");   // بعد ما فضينا، نقدر نضيف تاني (لف)
        check(queue.peek().getOrderId() == 5003, "the front is now order 5003");   // الـ front بقى 5003
        check(queue.containsProduct(1), "containsProduct() sees a product inside a pending order");   // كل الطلبات فيها منتج 1

        RecentStack stack = new RecentStack();
        for (int i = 1; i <= RecentStack.CAPACITY; i++) {   // نملا الـ stack
            stack.push(i);
        }
        check(stack.count() == 10 && stack.peek() == 10, "stack fills to 10, newest on top");   // اتملت لـ 10، فوق = الأحدث
        stack.push(11);   // نضيف عنصر جديد والسعة كاملة
        check(stack.count() == 1 && stack.peek() == 11, "a full stack is cleared before the push");   // اتمسح وبقى فيه عنصر واحد
        check(stack.toArray()[0] == 11, "toArray() returns most recent first");   // toArray بيرجع الأحدث الأول
    }

    private static void checkoutRollback() {   // ---------- اختبارات الـ Checkout rollback ----------
        System.out.println("Checkout validation");
        Store store = new Store();
        Product product = store.addProduct("Rollback Test", "Test", 50, 2);   // نضيف منتج بسعر 50 ومخزون 2
        int id = product.getProductId();                                    // نجيب الـ ID
        store.addToCart(id, 2);                                             // نضيف 2 للسلة
        store.updateStock(id, 1);                                           // نغيّر المخزون لـ 1 (أقل من الكمية)
        boolean refused = false;
        try {
            store.checkout();                              // نحاول نعمل checkout
        } catch (IllegalStateException e) {                // لو اترفض
            refused = true;                                // نسجّل الرفض
        }
        check(refused, "checkout is refused when stock dropped after the cart was filled");   // لازم يترفض
        check(store.cartLineCount() == 1, "the cart is unchanged after the failed checkout");   // السلة زي ما هي
        check(store.peekProduct(id).getStock() == 1, "stock is unchanged after the failed checkout");   // المخزون زي ما هو
        check(store.pendingOrderCount() == 0, "no order was queued");   // مفيش طلب اتضاف
        store.updateStock(id, 2);                           // نرجّع المخزون 2
        store.checkout();                                   // نعمل checkout تاني (هينجح)
        check(store.peekProduct(id).getStock() == 0, "a successful checkout reserves the stock");   // المخزون نقص
        check(store.cartLineCount() == 0, "a successful checkout clears the cart");   // السلة اتمسحت
        check(store.pendingOrderCount() == 1, "the order is queued");   // الطلب اتضاف
        store.processNextOrder();                           // نعالج الطلب
        check(store.peekProduct(id).getStock() == 0, "processing the order does not touch stock again");   // المخزون متغيّرش تاني
    }
}
