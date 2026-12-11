# Smart E-Commerce System (Java, console)

A single-store console application built for the assignment brief: a price-ordered
BST catalog, an 11-bucket hash table for ID lookup, a linked-list cart, a circular
queue of 5 pending orders and a 10-deep recent-view stack. No built-in collection
classes are used anywhere; every structure is built from nodes or plain arrays.

## Requirements

Java 8 or newer. The project was compiled and run with JDK 21 using
`javac -Xlint:all` and produced no warnings.

## Compile

```
cd smart-ecommerce
javac -Xlint:all -d out src/*.java
```

## Run

Interactive menu:

```
java -cp out Main
```

Scripted session (the one recorded in `session-output.txt`):

```
java -cp out Main --batch < session.txt > session-output.txt
```

`--batch` only changes presentation: it prints one `>> n) Menu item` line per
operation and echoes the values entered, instead of reprinting the whole menu.
The program still reads plain stdin, so the same binary runs interactively.

## Verify the rules automatically

```
java -cp out SelfCheck
```

Prints one PASS/FAIL line per check and exits non-zero on failure; the recorded
run is in `selfcheck-output.txt` (57 of 57 passed).

## Source files

| File | Module |
|---|---|
| `src/Product.java` | product record (id, name, category, price, stock) |
| `src/ProductBST.java` | BST catalog: insert, delete, searchPrice, searchRange, findClosest, topKCheapest, topKExpensive, inorder/preorder/postorder, descending, findMin, findMax, height, size, countLeaves, display |
| `src/ProductHashTable.java` | 11 buckets, separate chaining: insert, get, remove, contains, count, display |
| `src/ShoppingCart.java` | singly linked list cart: addOrIncrease, remove, clear, quantityOf, count, display |
| `src/OrderQueue.java` | circular array queue, capacity 5: enqueue, dequeue, peek, containsProduct, count, display |
| `src/RecentStack.java` | array stack, capacity 10: push (clears when full), pop, clear, count, display |
| `src/Order.java`, `src/OrderItem.java` | a placed order and its price snapshot |
| `src/Store.java` | the store: owns all five modules and enforces every rule |
| `src/Main.java` | console menu and input handling |
| `src/SelfCheck.java` | 57 automated rule checks (empty tree, ties, deletions, queue wrap-around, checkout rollback) |

`REQUIREMENTS-MAP.md` maps every numbered requirement in the brief to the class
and method that satisfies it.

## Menu

Admin: add product, remove product by ID, update price, update stock, dashboard,
tree structure, tree statistics, preorder/postorder, hash table.
Customer: browse ascending/descending, search by ID, exact price, price range,
closest to budget, top-K cheapest, top-K most expensive.
Cart and orders: add to cart, remove from cart, show cart, checkout, pending
orders, process next order.
Recently viewed: show history, clear history.

## Design notes

- **One object per product.** `Store.addProduct` creates one `Product` and hands
  the same reference to both `ProductBST.insert` and `ProductHashTable.insert`.
  A price or stock change made through the hash table is therefore visible in the
  BST node without any copying, and both structures are updated together on add,
  remove and price change.
- **BST key.** Nodes are ordered by price, then by product ID (smaller ID goes
  left). Because equal prices can sit on both sides of a node, `searchPrice`
  explores both subtrees at an equal-price node instead of only one side.
- **Price update.** `Store.updatePrice` deletes the node by its current key,
  changes the product's price, then reinserts it, so the ordering invariant holds
  after every update.
- **Deletion.** `ProductBST.delete` covers the leaf, one-child and two-child cases;
  the two-child case replaces the node with its inorder successor.
- **Checkout.** `Store.checkout` validates the cart, the queue capacity and every
  line's stock before it changes anything; only then does it snapshot the order
  (names, quantities, current prices), reserve stock, assign the order ID, clear
  the cart and enqueue the order. Any failure throws before the first mutation.
- **Stock timing.** Stock is reserved at checkout, not when an order is processed,
  so processing a pending order never touches stock again.
- **IDs.** Product IDs start at 1001 and order IDs at 5001, both increase by one
  and are only consumed by a successful operation, so a rejected add or checkout
  does not burn an ID.
- **No collections.** The only `java.util` import in the project is `Scanner`.

## Interpretations

Where the brief left a choice open, this is what the code does:

1. **History overflow.** "If full, clear the history before pushing" is
   implemented literally: the stack is emptied and then the new ID is pushed, so
   after an overflow the history holds exactly one entry.
2. **What pushes history.** Only the explicit "search by ID" operation
   (`Store.searchById`) pushes an ID. Internal lookups (cart, checkout, removal
   checks) do not, otherwise admin work would fill the customer's history.
3. **Removal by ID.** The BST is keyed by price and ID, so removal first looks the
   product up in the hash table to learn its current price, then deletes the node
   with that key. The hash table entry is removed after the BST delete succeeds.
4. **Empty tree.** `findMin`/`findMax` return `null` and `display()` prints
   `(empty tree)`; `height()` returns 0, `size()` 0, `countLeaves()` 0.
5. **Validation order at checkout.** Cart empty is reported first, then a full
   queue, then insufficient stock. All three are checked before any change.
6. **Out-of-stock products.** They appear in closest/top-K/range results marked
   `[OUT OF STOCK]`, and adding one to the cart is refused with "only 0 in stock".
7. **Whole-number prices.** Prices are `int`, so "closest to budget" compares
   integer distances; ties go to the lower price, then the lower product ID.
8. **Cart order.** Cart lines are kept in insertion order; adding an existing
   product increases its quantity instead of adding a second line.
