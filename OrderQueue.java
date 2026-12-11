/**
 * Pending orders in a circular queue with a fixed capacity of 5.
 * FIFO: the order at the front is the oldest and is processed first.
 */
public class OrderQueue {   // طابور دائري للطلبات المعلّقة

    /** Fixed capacity required by the spec, kept as a constant. */
    public static final int CAPACITY = 5;   // سعة ثابتة = 5 (متطلب الـ spec)

    private final Order[] orders = new Order[CAPACITY];   // مصفوفة الطلبات
    private int front;                                    // مؤشر أول عنصر (الأقدم)
    private int count;                                    // عدد العناصر الحالية

    public int count() {          // getter للعدد
        return count;
    }

    public boolean isEmpty() {    // هل الطابور فاضي؟
        return count == 0;
    }

    public boolean isFull() {     // هل الطابور كامل؟
        return count == CAPACITY;
    }

    /** Adds an order at the rear. Returns false when the queue is full. */
    public boolean enqueue(Order order) {   // إضافة طلب
        if (order == null) {                // حماية من null
            throw new IllegalArgumentException("cannot enqueue a null order");
        }
        if (isFull()) {                     // لو كامل
            return false;                   // نرفض (مش استثناء — "فشل" عادي)
        }
        orders[(front + count) % CAPACITY] = order;   // نحسب مكان الـ rear ونخزّن
        count++;                                      // نزوّد العدد
        return true;                                  // نجح
    }

    /** Removes and returns the oldest order, or null when the queue is empty. */
    public Order dequeue() {   // إزالة أقدم طلب
        if (isEmpty()) {       // لو فاضي
            return null;       // نرجّع null
        }
        Order order = orders[front];          // نحفظ الطلب
        orders[front] = null;                 // نفرّغ المكان (للـ GC)
        front = (front + 1) % CAPACITY;       // نقدّم الـ front دائريًا
        count--;                              // نقلّل العدد
        return order;                         // نرجّع الطلب
    }

    public Order peek() {   // رؤية أول طلب بدون إزالة
        return isEmpty() ? null : orders[front];
    }

    /** True when any pending order contains this product (used to block product removal). */
    public boolean containsProduct(int productId) {   // هل منتج موجود في أي طلب؟
        for (int i = 0; i < count; i++) {             // لكل طلب
            Order order = orders[(front + i) % CAPACITY];   // نحسب مكانه دائريًا
            for (int j = 0; j < order.getItemCount(); j++) {   // لكل سطر في الطلب
                if (order.itemAt(j).getProductId() == productId) {   // لو لقينا المنتج
                    return true;                       // أيوة
                }
            }
        }
        return false;   // مش موجود
    }

    public void display() {   // عرض الطابور
        System.out.println("  Pending orders (circular queue, capacity " + CAPACITY + "): "
                + count + " waiting");
        if (count == 0) {     // لو فاضي
            System.out.println("    (no pending orders)");
            return;
        }
        for (int i = 0; i < count; i++) {   // لكل طلب
            Order order = orders[(front + i) % CAPACITY];   // نحسب مكانه
            System.out.printf("    %d) order #%d  %d line(s)  total %d%n",
                    i + 1, order.getOrderId(), order.getItemCount(), order.getTotal());
        }
    }
}
