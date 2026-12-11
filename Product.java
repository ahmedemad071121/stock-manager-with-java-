/**
 * One product in the catalog.
 *
 * A single Product object is referenced by both the price-ordered BST and the
 * hash table, so the two structures always show the same data (spec: "The hash
 * table and BST must reference the same product objects and remain synchronized").
 */
public class Product {   // كلاس المنتج — أبسط كلاس في المشروع

    private final int productId;   // رقم المنتج (ثابت، بيتعيّن مرة واحدة، عمره ما بيتغيّر)
    private String name;           // اسم المنتج (مش final — نظريًا ممكن يتغيّر)
    private String category;       // فئة المنتج (مش final)
    private int price;             // السعر (جزء من مفتاح BST — بيتغيّر بـ setPrice)
    private int stock;             // المخزون (بيتغيّر بـ setStock و reserve)

    public Product(int productId, String name, String category, int price, int stock) {   // constructor
        if (price <= 0) {                                    // تحقق: السعر لازم > 0
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        if (stock < 0) {                                     // تحقق: المخزون >= 0
            throw new IllegalArgumentException("stock may not be negative");
        }
        this.productId = productId;                          // نعيّن الـ ID (final → مرة واحدة)
        this.name = name;                                    // نخزّن الاسم
        this.category = category;                            // نخزّن الفئة
        this.price = price;                                  // نخزّن السعر (بعد التحقق)
        this.stock = stock;                                  // نخزّن المخزون (بعد التحقق)
    }

    public int getProductId() {   // getter للـ ID
        return productId;
    }

    public String getName() {     // getter للاسم
        return name;
    }

    public String getCategory() { // getter للفئة
        return category;
    }

    public int getPrice() {       // getter للسعر
        return price;
    }

    public int getStock() {       // getter للمخزون
        return stock;
    }

    public boolean isOutOfStock() {   // هل المنتج خلص؟
        return stock == 0;            // بترجّع true لو المخزون صفر
    }

    /** Used by a price update: the BST node is deleted first, then the price changes, then reinserted. */
    public void setPrice(int newPrice) {   // تعديل السعر (يستخدمها Store.updatePrice)
        if (newPrice <= 0) {               // تحقق: السعر الجديد لازم > 0
            throw new IllegalArgumentException("price must be a positive whole number");
        }
        price = newPrice;                  // نغيّر السعر (الـ BST مسؤولية Store)
    }

    public void setStock(int newStock) {   // تعديل المخزون
        if (newStock < 0) {                // تحقق: المخزون >= 0
            throw new IllegalArgumentException("stock may not be negative");
        }
        stock = newStock;                  // نغيّر المخزون
    }

    /** Called only after checkout has validated the whole cart against current stock. */
    public void reserve(int amount) {   // حجز كمية من المخزون (بتستخدمها Store.checkout)
        if (amount <= 0) {              // تحقق: الكمية > 0
            throw new IllegalArgumentException("reserved quantity must be positive");
        }
        if (amount > stock) {           // تحقق: الكمية لا تتجاوز المخزون
            throw new IllegalStateException("stock would go below zero");
        }
        stock -= amount;                // نطرح الكمية من المخزون
    }

    /** Single-line description used by every display() in the system. */
    public String oneLine() {   // وصف في سطر واحد (يستخدم في كل عرض)
        String flag = (stock == 0) ? "   [OUT OF STOCK]" : "";   // لو خلص → نضيف علامة
        return String.format("#%d  %-14s %-12s price=%5d  stock=%3d%s",   // تنسيق منسّق
                productId, name, category, price, stock, flag);
    }

    public void display() {   // عرض المنتج (سطر واحد)
        System.out.println("  " + oneLine());   // نستخدم oneLine
    }
}
