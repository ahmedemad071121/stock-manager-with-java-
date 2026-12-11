/**
 * A placed order: immutable snapshot of what was bought, at which prices.
 * Orders live in the circular OrderQueue until they are processed.
 */
public class Order {   // كلاس يمثّل طلب واحد بعد الـ Checkout

    private final int orderId;           // رقم الطلب (ثابت، مبيتغيّرش)
    private final OrderItem[] items;     // مصفوفة سطور الطلب (نسخة خاصة بنا)
    private final int itemCount;         // عدد السطور (مخزّن عشان منستناش length كل مرة)
    private final int total;             // المجموع الكلي (بيتحسب مرة واحدة في الـ constructor)

    public Order(int orderId, OrderItem[] items) {   // الـ constructor بياخد رقم الطلب ومصفوفة السطور
        this.orderId = orderId;                       // نخزّن رقم الطلب
        this.itemCount = items.length;                // عدد السطور = طول المصفوفة الجاية
        this.items = new OrderItem[itemCount];        // نعمل مصفوفة جديدة (نسخة دفاعية) عشان نحمي نفسنا من التعديل الخارجي
        int sum = 0;                                  // متغير لحساب المجموع
        for (int i = 0; i < itemCount; i++) {         // لف على كل سطر
            this.items[i] = items[i];                 // ننسخ المرجع (نفس الـ OrderItem — هو نفسه immutable)
            sum += items[i].lineTotal();              // نضيف إجمالي السطر للمجموع
        }
        this.total = sum;                             // نخزّن المجموع النهائي
    }

    public int getOrderId() {   // getter لرقم الطلب
        return orderId;
    }

    public int getTotal() {     // getter للمجموع الكلي
        return total;
    }

    public int getItemCount() { // getter لعدد السطور
        return itemCount;
    }

    public int size() {         // alias لـ getItemCount (بعض الكود بيستخدم size)
        return itemCount;
    }

    public OrderItem itemAt(int index) {   // الوصول لسطر معيّن بالـ index
        return items[index];               // (من غير تحقق — المسؤولية على اللي بينادي)
    }

    public int totalQuantity() {   // مجموع الكميات (مش السطور — عدد القطع الكلي)
        int q = 0;                 // عدّاد
        for (int i = 0; i < itemCount; i++) {   // لف على كل سطر
            q += items[i].getQuantity();        // نضيف كمية السطر
        }
        return q;                  // نرجّع الإجمالي
    }

    public void display() {   // عرض الفاتورة بالكامل
        System.out.println("  +---------------------------- RECEIPT ----------------------------");
        System.out.printf("  | Order #%d   %d line(s), %d item(s)%n", orderId, itemCount, totalQuantity());   // رأس الفاتورة
        for (int i = 0; i < itemCount; i++) {   // لف على السطور
            items[i].display();                 // نعرض كل سطر (الشغل الفعلي في OrderItem)
        }
        System.out.printf("  | TOTAL: %d%n", total);   // نطبع المجموع
        System.out.println("  +-----------------------------------------------------------------");
    }
}
