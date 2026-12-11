/**
 * One line of a placed order. Name, quantity and unit price are copied at
 * checkout time, so a pending order keeps its original prices even if the
 * catalog price changes afterwards.
 */
public class OrderItem {   // سطر واحد في فاتورة الطلب

    private final int productId;    // رقم المنتج (ثابت)
    private final String name;      // اسم المنتج وقت الشراء (ثابت)
    private final int quantity;     // الكمية المطلوبة (ثابتة)
    private final int unitPrice;    // سعر الوحدة وقت الشراء (ثابت)

    public OrderItem(int productId, String name, int quantity, int unitPrice) {   // constructor
        this.productId = productId;   // نخزّن الـ ID
        this.name = name;             // نخزّن الاسم
        this.quantity = quantity;     // نخزّن الكمية
        this.unitPrice = unitPrice;   // نخزّن سعر الوحدة
    }

    public int getProductId() {   // getter للـ ID
        return productId;
    }

    public String getName() {     // getter للاسم
        return name;
    }

    public int getQuantity() {    // getter للكمية
        return quantity;
    }

    public int getUnitPrice() {   // getter لسعر الوحدة
        return unitPrice;
    }

    public int lineTotal() {      // إجمالي السطر
        return quantity * unitPrice;   // الكمية × سعر الوحدة
    }

    public void display() {   // طباعة سطر الفاتورة
        System.out.printf("    #%d  %-14s %2d x %5d = %7d%n",
                productId, name, quantity, unitPrice, lineTotal());
    }
}
