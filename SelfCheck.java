/**
 * Small verification harness for the rules that a menu-driven session cannot
 * show directly: empty-tree behaviour, equal-price ordering, the three deletion
 * cases in isolation, tie rules, queue wrap-around and stack overflow.
 *
 * Run it with:  java -cp out SelfCheck
 * It prints one PASS/FAIL line per check and exits with status 1 if any check fails.
 */
public class SelfCheck {

    private static int checks;
    private static int failures;

    private static void check(boolean condition, String what) {
        checks++;
        if (condition) {
            System.out.println("  PASS  " + what);
        } else {
            failures++;
            System.out.println("  FAIL  " + what);
        }
    }

    private static Product product(int id, int price, int stock) {
        return new Product(id, "P" + id, "Test", price, stock);
    }

    public static void main(String[] args) {
        emptyTree();
        equalPrices();
        deletionCases();
        closestAndTopK();
        hashTable();
        cartQueueStack();
        checkoutRollback();

        System.out.println();
        System.out.println("  " + (checks - failures) + " of " + checks + " checks passed");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void emptyTree() {
        System.out.println("Empty BST");
        ProductBST tree = new ProductBST();
        check(tree.size() == 0, "size() is 0");
        check(tree.height() == 0, "height() is 0 (levels)");
        check(tree.countLeaves() == 0, "countLeaves() is 0");
        check(tree.findMin() == null, "findMin() returns null");
        check(tree.findMax() == null, "findMax() returns null");
        check(tree.searchPrice(10).length == 0, "searchPrice() returns no matches");
        check(tree.searchRange(1, 100).length == 0, "searchRange() returns no matches");
        check(tree.topKCheapest(3).length == 0, "topKCheapest() returns no matches");
        check(tree.topKExpensive(3).length == 0, "topKExpensive() returns no matches");
        check(tree.findClosest(100) == null, "findClosest() returns null");
        tree.display();   // must not throw
        check(true, "display() on an empty tree does not throw");
    }

    private static void equalPrices() {
        System.out.println("Equal prices");
        ProductBST tree = new ProductBST();
        tree.insert(product(1003, 25, 1));
        tree.insert(product(1001, 25, 1));
        tree.insert(product(1002, 25, 1));
        Product[] matches = tree.searchPrice(25);
        check(matches.length == 3, "searchPrice(25) returns all 3 matches");
        check(matches[0].getProductId() == 1001 && matches[1].getProductId() == 1002
                && matches[2].getProductId() == 1003, "equal prices are ordered by product ID");
        check(tree.size() == 3, "size() counts all 3");
        check(tree.height() == 3, "height() is 3 for this right-leaning run");
        check(!tree.insert(product(1002, 25, 1)), "insert() refuses a duplicate product ID");
    }

    private static void deletionCases() {
        System.out.println("Deletion cases");
        ProductBST tree = new ProductBST();
        Product leaf = product(2, 20, 1);
        Product oneChild = product(3, 30, 1);
        Product twoChildren = product(4, 40, 1);
        tree.insert(product(1, 10, 1));
        tree.insert(leaf);
        tree.insert(oneChild);
        tree.insert(twoChildren);
        tree.insert(product(5, 50, 1));

        check(tree.delete(leaf) && tree.size() == 4, "leaf deleted, size 4");
        check(tree.delete(oneChild) && tree.size() == 3, "one-child node deleted, size 3");
        check(tree.delete(twoChildren) && tree.size() == 2, "two-child node deleted, size 2");
        Product[] left = tree.inorder();
        check(left.length == 2 && left[0].getProductId() == 1 && left[1].getProductId() == 5,
                "inorder still ascending after the three deletions");
        check(!tree.delete(product(99, 10, 1)), "deleting a product that is not in the tree returns false");
    }

    private static void closestAndTopK() {
        System.out.println("Closest and top-K");
        ProductBST tree = new ProductBST();
        Product cheap = product(7, 10, 1);
        Product dear = product(8, 20, 1);
        Product middle = product(9, 15, 0);
        tree.insert(cheap);
        tree.insert(dear);
        tree.insert(middle);

        check(tree.findClosest(15) == middle, "exact budget hit");
        check(tree.findClosest(15).getProductId() == 9, "exact hit returns the right product");
        check(tree.findClosest(12).getProductId() == 7, "tie 10 vs 15 at budget 12 picks the lower price");
        check(tree.findClosest(100).getProductId() == 8, "budget above the catalog picks the dearest");
        check(tree.topKCheapest(2).length == 2 && tree.topKCheapest(2)[0].getPrice() == 10,
                "topKCheapest(2) starts at the cheapest");
        check(tree.topKExpensive(1)[0].getProductId() == 8, "topKExpensive(1) returns the dearest");
        check(tree.topKCheapest(10).length == 3, "K larger than the catalog returns every product");
    }

    private static void hashTable() {
        System.out.println("Hash table");
        ProductHashTable table = new ProductHashTable();
        check(table.bucketCount() == 11, "11 buckets");
        for (int i = 0; i < 12; i++) {
            table.insert(product(1001 + i, 10 + i, 1));
        }
        check(table.count() == 12, "count() is 12 after 12 inserts");
        check(table.get(1005) != null && table.get(1005).getPrice() == 14, "get() returns the right product");
        check(table.longestChain() >= 2, "colliding IDs share a bucket (separate chaining)");
        check(table.remove(1005) != null && table.count() == 11, "remove() drops the entry and the count");
        check(table.get(1005) == null, "the removed ID is gone");
        check(table.remove(1005) == null, "removing it twice returns null");
    }

    private static void cartQueueStack() {
        System.out.println("Cart, queue and stack");
        ShoppingCart cart = new ShoppingCart();
        cart.addOrIncrease(1, 2);
        cart.addOrIncrease(2, 1);
        cart.addOrIncrease(1, 3);
        check(cart.count() == 2, "cart keeps one line per product");
        check(cart.quantityOf(1) == 5, "adding the same product increases its quantity");
        check(cart.totalQuantity() == 6, "total quantity is 6");
        check(cart.remove(1) && cart.count() == 1, "remove() drops a line");

        OrderQueue queue = new OrderQueue();
        for (int i = 0; i < OrderQueue.CAPACITY; i++) {
            queue.enqueue(new Order(5001 + i, new OrderItem[] {new OrderItem(1, "P1", 1, 10)}));
        }
        check(queue.isFull() && queue.count() == 5, "queue fills to capacity 5");
        check(!queue.enqueue(new Order(5999, new OrderItem[] {new OrderItem(1, "P1", 1, 10)})),
                "a sixth order is refused");
        check(queue.dequeue().getOrderId() == 5001, "dequeue returns the oldest order first");
        check(queue.dequeue().getOrderId() == 5002, "FIFO order is preserved");
        check(queue.enqueue(new Order(5006, new OrderItem[] {new OrderItem(1, "P1", 1, 10)}))
                && queue.count() == 4, "the freed slots are reused (circular queue)");
        check(queue.peek().getOrderId() == 5003, "the front is now order 5003");
        check(queue.containsProduct(1), "containsProduct() sees a product inside a pending order");

        RecentStack stack = new RecentStack();
        for (int i = 1; i <= RecentStack.CAPACITY; i++) {
            stack.push(i);
        }
        check(stack.count() == 10 && stack.peek() == 10, "stack fills to 10, newest on top");
        stack.push(11);
        check(stack.count() == 1 && stack.peek() == 11, "a full stack is cleared before the push");
        check(stack.toArray()[0] == 11, "toArray() returns most recent first");
    }

    private static void checkoutRollback() {
        System.out.println("Checkout validation");
        Store store = new Store();
        Product product = store.addProduct("Rollback Test", "Test", 50, 2);
        int id = product.getProductId();
        store.addToCart(id, 2);
        store.updateStock(id, 1);
        boolean refused = false;
        try {
            store.checkout();
        } catch (IllegalStateException e) {
            refused = true;
        }
        check(refused, "checkout is refused when stock dropped after the cart was filled");
        check(store.cartLineCount() == 1, "the cart is unchanged after the failed checkout");
        check(store.peekProduct(id).getStock() == 1, "stock is unchanged after the failed checkout");
        check(store.pendingOrderCount() == 0, "no order was queued");
        store.updateStock(id, 2);
        store.checkout();
        check(store.peekProduct(id).getStock() == 0, "a successful checkout reserves the stock");
        check(store.cartLineCount() == 0, "a successful checkout clears the cart");
        check(store.pendingOrderCount() == 1, "the order is queued");
        store.processNextOrder();
        check(store.peekProduct(id).getStock() == 0, "processing the order does not touch stock again");
    }
}

