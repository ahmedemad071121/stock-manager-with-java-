import java.util.Scanner;   // استيراد كلاس Scanner لقراءة المدخلات من الـ Console

/**
 * Console front end for the Smart E-Commerce System.
 * It only reads input and prints results; every rule lives in Store and the
 * data structures.
 */
public class Main {   // الكلاس الرئيسي اللي فيه نقطة البداية (main)

    private static final Scanner IN = new Scanner(System.in);   // Scanner واحد ثابت لكل البرنامج لقراءة السطور
    private static final Store STORE = new Store();             // نسخة واحدة من Store — هي اللي فيها كل المنطق

    /** Batch mode prints one line per operation instead of the whole menu each time. */
    private static boolean batch = false;   // فلاج: هل إحنا في وضع Batch (سكريبت) ولا وضع تفاعلي؟

    public static void main(String[] args) {   // نقطة دخول البرنامج
        for (int i = 0; i < args.length; i++) {   // لف على الـ arguments اللي جايه من سطر الأوامر
            if ("--batch".equals(args[i])) {      // لو لقينا --batch
                batch = true;                     // نشغّل وضع Batch
            }
        }
        printBanner();   // طباعة البانر (شكل العنوان فوق)
        boolean running = true;   // متغير التحكم في الحلقة الرئيسية
        while (running) {         // فضل شغّل لحد ما المستخدم يختار خروج
            if (!batch) {         // لو مش في Batch
                printMenu();      // نعرض المنيو
            }
            String line = readLine("Choice: ");   // نقرأ اختيار المستخدم
            if (line == null) {                   // لو الـ input خلص (EOF)
                break;                            // نخرج من الحلقة
            }
            line = line.trim();                   // نشيل المسافات الزايدة
            if (line.isEmpty()) {                 // لو السطر فاضي
                continue;                         // نتجاهله ونكمل
            }
            if (line.startsWith("#")) {           // لو السطر بيبدأ بـ # (marker في السكريبت)
                if (!batch) {                     // في الوضع التفاعلي
                    System.out.println(line);     // نطبعه زي ما هو
                }
                continue;                         // ونتجاهله كأمر
            }
            int choice;                           // رقم الاختيار
            try {
                choice = Integer.parseInt(line);  // نحاول نحوّله لرقم
            } catch (NumberFormatException e) {   // لو مش رقم
                System.out.println("  ! Please enter a menu number.");   // نطبع خطأ
                continue;                         // ونكمل
            }
            if (batch) {                          // في وضع Batch
                System.out.println(">> " + choice + ") " + menuTitle(choice));   // نطبع سطر ملخص للعملية
            }
            try {
                running = handle(choice);         // ننفّذ الاختيار (لو رجّع false يبقى خروج)
            } catch (IllegalArgumentException | IllegalStateException e) {   // لو حصل خطأ منطقي
                System.out.println("  -> Rejected: " + e.getMessage());       // نطبعه كـ "مرفوض"
            }
            System.out.println();                 // سطر فاضي للفصل بين العمليات
        }
        System.out.println("Session ended.");     // رسالة نهاية الجلسة
    }

    private static void printBanner() {   // تطبع شكل العنوان في أول البرنامج
        System.out.println("======================================================");
        System.out.println("  SMART E-COMMERCE SYSTEM");
        System.out.println("  BST catalog + 11-bucket hash table + linked-list cart");
        System.out.println("  + circular order queue (5) + recent-history stack (10)");
        System.out.println("======================================================");
    }

    private static void printMenu() {   // تطبع المنيو الكامل (بيتعرض في الوضع التفاعلي بس)
        System.out.println("------------------------------------------------------");
        System.out.println(" ADMIN");                                       // قسم الأدمن
        System.out.println("   1) Add product          2) Remove product by ID");
        System.out.println("   3) Update price         4) Update stock");
        System.out.println("   5) Dashboard            6) Display tree structure");
        System.out.println("   7) Tree statistics      8) Preorder / postorder");
        System.out.println("   9) Display hash table");
        System.out.println(" CUSTOMER");                                    // قسم العميل
        System.out.println("  10) Browse ascending    11) Browse descending");
        System.out.println("  12) Search by ID        13) Search exact price");
        System.out.println("  14) Search price range  15) Closest to budget");
        System.out.println("  16) Top K cheapest      17) Top K most expensive");
        System.out.println(" CART AND ORDERS");                             // قسم السلة والطلبات
        System.out.println("  18) Add to cart         19) Remove from cart");
        System.out.println("  20) Show cart           21) Place order (checkout)");
        System.out.println("  22) Pending orders      23) Process next order (FIFO)");
        System.out.println(" RECENTLY VIEWED");                             // قسم المشاهدات الأخيرة
        System.out.println("  24) Show history        25) Clear history");
        System.out.println("   0) Exit");                                    // الخروج
        System.out.println("------------------------------------------------------");
    }

    /** Returns false when the session should end. */
    private static boolean handle(int choice) {   // ينفّذ الاختيار، ويرجّع false لو المستخدم طلب خروج
        switch (choice) {                          // switch على رقم الاختيار
            case 1: {                              // إضافة منتج
                String name = readLine("  product name: ");       // نقرأ الاسم
                String category = readLine("  category: ");        // نقرأ الفئة
                int price = readInt("  price (whole number > 0): ");   // نقرأ السعر
                int stock = readInt("  stock (whole number >= 0): ");  // نقرأ المخزون
                Product product = STORE.addProduct(name, category, price, stock);   // نضيف المنتج في Store
                System.out.println("  -> Added " + product.oneLine());              // نطبع ملخص المنتج
                return true;                       // نكمل
            }
            case 2: {                              // حذف منتج بالـ ID
                int id = readInt("  product ID to remove: ");   // نقرأ الـ ID
                System.out.println("  -> " + STORE.removeProduct(id));   // نطلب الحذف من Store
                return true;
            }
            case 3: {                              // تعديل السعر
                int id = readInt("  product ID: ");       // نقرأ الـ ID
                int price = readInt("  new price (> 0): ");   // نقرأ السعر الجديد
                System.out.println("  -> " + STORE.updatePrice(id, price));   // نطلب التعديل
                return true;
            }
            case 4: {                              // تعديل المخزون
                int id = readInt("  product ID: ");
                int stock = readInt("  new stock (>= 0): ");
                System.out.println("  -> " + STORE.updateStock(id, stock));
                return true;
            }
            case 5:                                // عرض الـ Dashboard
                STORE.displayDashboard();          // نستدعي دالة العرض
                return true;
            case 6:                                // عرض شكل الشجرة
                STORE.displayTree();
                return true;
            case 7:                                // إحصائيات الشجرة
                STORE.displayStatistics();
                return true;
            case 8:                                // Preorder / Postorder
                STORE.displayPreorderPostorder();
                return true;
            case 9:                                // عرض الـ hash table
                STORE.displayHashTable();
                return true;
            case 10:                               // تصفح تصاعدي
                STORE.displayAscending();
                return true;
            case 11:                               // تصفح تنازلي
                STORE.displayDescending();
                return true;
            case 12: {                             // بحث بالـ ID
                int id = readInt("  product ID: ");
                Product product = STORE.searchById(id);   // البحث (بيدفع في history كمان)
                System.out.println("  -> found " + product.oneLine());
                return true;
            }
            case 13: {                             // بحث بسعر محدد
                int price = readInt("  exact price: ");
                Product[] matches = STORE.searchPrice(price);   // كل المنتجات بنفس السعر
                STORE.printProducts("Products priced exactly " + price + " (all matches)", matches);
                return true;
            }
            case 14: {                             // بحث بمدى سعر
                int min = readInt("  minimum price: ");
                int max = readInt("  maximum price: ");
                Product[] matches = STORE.searchRange(min, max);   // منتجات بين min و max
                STORE.printProducts("Products priced " + min + " to " + max + " inclusive", matches);
                return true;
            }
            case 15: {                             // أقرب منتج لميزانية
                int budget = readInt("  budget: ");
                Product closest = STORE.findClosest(budget);   // المنتج الأقرب
                if (closest == null) {
                    System.out.println("  -> the catalog is empty, no recommendation");
                } else {
                    System.out.println("  -> closest to budget " + budget + " (ties: lower price, then lower ID):");
                    System.out.println("     " + closest.oneLine());
                }
                return true;
            }
            case 16: {                             // أرخص K منتجات
                int k = readInt("  K: ");
                STORE.printProducts("Top " + k + " cheapest (BST, stops after K)", STORE.topKCheapest(k));
                return true;
            }
            case 17: {                             // أغلى K منتجات
                int k = readInt("  K: ");
                STORE.printProducts("Top " + k + " most expensive (BST, stops after K)", STORE.topKExpensive(k));
                return true;
            }
            case 18: {                             // إضافة للسلة
                int id = readInt("  product ID: ");
                int quantity = readInt("  quantity (> 0): ");
                System.out.println("  -> " + STORE.addToCart(id, quantity));
                return true;
            }
            case 19: {                             // حذف من السلة
                int id = readInt("  product ID: ");
                System.out.println("  -> " + STORE.removeFromCart(id));
                return true;
            }
            case 20:                               // عرض السلة
                STORE.displayCart();
                return true;
            case 21: {                             // تنفيذ الطلب (Checkout)
                Order order = STORE.checkout();    // نعمل checkout
                System.out.println("  -> order #" + order.getOrderId() + " placed, stock reserved, cart cleared");
                order.display();                   // نعرض الفاتورة
                return true;
            }
            case 22:                               // عرض الطلبات المعلّقة
                STORE.displayPendingOrders();
                return true;
            case 23: {                             // معالجة أقدم طلب (FIFO)
                Order order = STORE.processNextOrder();
                System.out.println("  -> processing order #" + order.getOrderId()
                        + " (removed from the queue; stock was reserved at checkout, not now)");
                order.display();
                return true;
            }
            case 24:                               // عرض سجل المشاهدات
                STORE.displayRecentHistory();
                return true;
            case 25:                               // تفريغ السجل
                STORE.clearRecentHistory();
                System.out.println("  -> recent history cleared");
                return true;
            case 0:                                // الخروج
                return false;                      // نرجع false عشان الحلقة الرئيسية توقف
            default:                               // رقم غير موجود في المنيو
                System.out.println("  ! There is no menu option " + choice + ".");
                return true;                       // نكمل عادي
        }
    }

    private static String readLine(String prompt) {   // تقرأ سطر من المستخدم
        if (!batch) {                                 // لو وضع تفاعلي
            System.out.print(prompt);                 // نعرض الرسالة (الـ prompt)
        }
        if (!IN.hasNextLine()) {                      // لو مفيش سطر جديد (EOF)
            return null;                              // نرجّع null
        }
        String line = IN.nextLine();                  // نقرأ السطر
        if (batch) {                                  // في وضع Batch
            String trimmed = line.trim();
            System.out.println(trimmed.startsWith("#") ? trimmed : prompt + trimmed);   // نطبع السطر (مع الـ prompt لو مش marker)
        }
        return line;                                  // نرجّع السطر
    }

    /** Short name of a menu option, used by the batch transcript. */
    private static String menuTitle(int choice) {   // ترجّع اسم قصير لكل رقم اختيار (للاستخدام في وضع Batch)
        switch (choice) {
            case 1: return "Add product";
            case 2: return "Remove product by ID";
            case 3: return "Update price";
            case 4: return "Update stock";
            case 5: return "Dashboard";
            case 6: return "Display tree structure";
            case 7: return "Tree statistics";
            case 8: return "Preorder / postorder";
            case 9: return "Display hash table";
            case 10: return "Browse ascending";
            case 11: return "Browse descending";
            case 12: return "Search by ID";
            case 13: return "Search exact price";
            case 14: return "Search price range";
            case 15: return "Closest to budget";
            case 16: return "Top K cheapest";
            case 17: return "Top K most expensive";
            case 18: return "Add to cart";
            case 19: return "Remove from cart";
            case 20: return "Show cart";
            case 21: return "Place order (checkout)";
            case 22: return "Pending orders";
            case 23: return "Process next order (FIFO)";
            case 24: return "Show history";
            case 25: return "Clear history";
            case 0: return "Exit";
            default: return "unknown option";
        }
    }

    private static int readInt(String prompt) {   // تقرأ عدد صحيح من المستخدم (مع إعادة المحاولة لو غلط)
        while (true) {                            // فضل حاول
            String line = readLine(prompt);       // اقرأ سطر
            if (line == null) {                   // لو الـ input خلص
                throw new IllegalStateException("input ended");   // ارمي استثناء
            }
            try {
                return Integer.parseInt(line.trim());   // حاول تحوّله لرقم وترجعه
            } catch (NumberFormatException e) {   // لو مش رقم
                System.out.println("  ! Not a whole number, try again.");   // اطبع خطأ وكرر
            }
        }
    }
}
