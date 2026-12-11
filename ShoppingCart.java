/**
 * The single active customer cart: a singly linked list of line items.
 * Each line stores a product ID and a quantity; adding the same product again
 * increases the existing quantity instead of adding a second line.
 */
public class ShoppingCart {   // كلاس السلة (سلة واحدة فقط)

    private static final class Node {   // عقدة داخلية (private static) — مش بنكشفها للخارج
        private int productId;          // رقم المنتج
        private int quantity;           // الكمية
        private Node next;              // مرجع للعقدة اللي بعدها

        Node(int productId, int quantity) {   // constructor للعقدة
            this.productId = productId;       // نخزّن الـ ID
            this.quantity = quantity;         // نخزّن الكمية
        }
    }

    private Node head;   // أول عقدة في السلة (null لو السلة فاضية)
    private int count;   // عدد السطور (line items) — مش مجموع الكميات

    public int count() {          // getter لعدد السطور
        return count;
    }

    public boolean isEmpty() {    // هل السلة فاضية؟
        return head == null;
    }

    public boolean contains(int productId) {   // هل المنتج موجود في السلة؟
        for (Node current = head; current != null; current = current.next) {   // لف على كل العقد
            if (current.productId == productId) {   // لو لقينا المنتج
                return true;                         // أيوة موجود
            }
        }
        return false;                                // مش موجود
    }

    public int quantityOf(int productId) {   // كمية منتج معيّن في السلة
        for (Node current = head; current != null; current = current.next) {   // لف
            if (current.productId == productId) {   // لو لقيناه
                return current.quantity;             // نرجّع كميته
            }
        }
        return 0;                                    // مش موجود → 0
    }

    /** Adds quantity, or increases the quantity of an existing line. */
    public void addOrIncrease(int productId, int quantity) {   // إضافة منتج أو زيادة كميته
        if (quantity <= 0) {                                   // الكمية لازم تكون موجبة
            throw new IllegalArgumentException("quantity must be a positive whole number");
        }
        for (Node current = head; current != null; current = current.next) {   // لف على العقد
            if (current.productId == productId) {   // لو المنتج موجود
                current.quantity += quantity;        // نزوّد الكمية على السطر الموجود
                return;                              // ونخرج (مش بنضيف سطر جديد)
            }
        }
        Node node = new Node(productId, quantity);   // مش موجود → نعمل عقدة جديدة
        if (head == null) {                          // لو السلة فاضية
            head = node;                             // العقدة الجديدة تبقى الـ head
        } else {
            Node tail = head;                        // نبدأ من الـ head
            while (tail.next != null) {              // نمشي لحد آخر عقدة
                tail = tail.next;
            }
            tail.next = node;                        // نربط آخر عقدة بالعقدة الجديدة
        }
        count++;                                     // زوّد عدد السطور
    }

    public boolean remove(int productId) {   // حذف منتج من السلة
        Node previous = null;                // العقدة السابقة (مبدئيًا null)
        for (Node current = head; current != null; current = current.next) {   // لف
            if (current.productId == productId) {   // لو لقينا المنتج
                if (previous == null) {             // لو هو الـ head
                    head = current.next;            // الـ head يبقى اللي بعده
                } else {                             // لو في النص أو الآخر
                    previous.next = current.next;    // نربط السابق باللي بعده (نتخطاه)
                }
                count--;                             // قلّل عدد السطور
                return true;                         // نجح الحذف
            }
            previous = current;                      // نحدّث السابق ونكمل
        }
        return false;                                // مش موجود → فشل
    }

    public void clear() {   // تفريغ السلة
        head = null;        // الـ head يبقى null (الـ GC هيمسح الباقي)
        count = 0;          // العدد صفر
    }

    public int totalQuantity() {   // مجموع الكميات (عدد القطع الكلي)
        int total = 0;             // عدّاد
        for (Node current = head; current != null; current = current.next) {   // لف
            total += current.quantity;   // نضيف كمية كل عقدة
        }
        return total;              // نرجّع الإجمالي
    }

    /** Position-based access so callers can walk the cart without seeing the nodes. */
    public int productIdAt(int index) {   // الوصول لمنتج بالـ position (بدون كشف العقد)
        return nodeAt(index).productId;
    }

    public int quantityAt(int index) {   // الوصول لكمية بالـ position
        return nodeAt(index).quantity;
    }

    private Node nodeAt(int index) {   // دالة داخلية: ترجّع العقدة عند index معيّن
        if (index < 0 || index >= count) {   // تحقق من الحدود
            throw new IndexOutOfBoundsException("cart line " + index + " does not exist");
        }
        Node current = head;                 // نبدأ من الـ head
        for (int i = 0; i < index; i++) {   // نمشي index خطوات
            current = current.next;
        }
        return current;                      // نرجّع العقدة
    }

    public void display() {   // عرض السلة
        System.out.println("  Cart (linked list): " + count + " line(s), " + totalQuantity() + " item(s)");
        if (head == null) {                     // لو فاضية
            System.out.println("    (cart is empty)");
            return;
        }
        for (Node current = head; current != null; current = current.next) {   // لف على العقد
            System.out.println("    product #" + current.productId + "  quantity " + current.quantity);
        }
    }
}
