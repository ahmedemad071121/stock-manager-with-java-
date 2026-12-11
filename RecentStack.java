/**
 * Recently viewed products, most recent on top: a stack backed by an array of
 * product IDs with a fixed capacity of 10. When it is full, the whole history is
 * cleared before the new ID is pushed (spec rule).
 */
public class RecentStack {   // كلاس سجل المشاهدات الأخيرة

    /** Fixed capacity required by the spec, kept as a constant. */
    public static final int CAPACITY = 10;   // سعة ثابتة = 10 (متطلب الـ spec)

    private final int[] ids = new int[CAPACITY];   // مصفوفة بتخزّن IDs المنتجات
    private int count;                              // عدد العناصر الحالية

    public int count() {          // getter لعدد العناصر
        return count;
    }

    public boolean isEmpty() {    // هل الـ stack فاضي؟
        return count == 0;
    }

    public boolean isFull() {     // هل الـ stack كامل؟
        return count == CAPACITY;
    }

    /** Pushes a product ID; clears the history first if the stack is already full. */
    public void push(int productId) {   // إضافة ID
        if (isFull()) {                 // لو الـ stack كامل
            clear();                    // امسح كل السجل الأول (قاعدة الـ spec)
        }
        ids[count++] = productId;       // خزّن الـ ID في المكان الحالي وزوّد count
    }

    /** Removes and returns the most recent ID, or -1 when empty. */
    public int pop() {                  // شيل وارجّع الأحدث
        if (count == 0) {               // لو فاضي
            return -1;                  // نرجّع -1 (قيمة معنوية: مفيش)
        }
        return ids[--count];            // قلّل count الأول، بعدين ارجّع العنصر
    }

    public int peek() {                 // ارجّع الأحدث من غير شيل
        return count == 0 ? -1 : ids[count - 1];   // لو فاضي -1، غير كده آخر عنصر
    }

    public void clear() {               // تفريغ السجل
        count = 0;                      // بنصفّر العداد بس (المصفوفة تتكتب عليها بعدين)
    }

    /** Copy of the IDs, most recent first. */
    public int[] toArray() {            // نرجّع نسخة من العناصر بترتيب "الأحدث الأول"
        int[] out = new int[count];     // مصفوفة جديدة بحجم عدد العناصر الحالي
        for (int i = 0; i < count; i++) {       // لف على العناصر
            out[i] = ids[count - 1 - i];        // نعكس الترتيب: آخر عنصر يبقى الأول
        }
        return out;                     // نرجّع النسخة
    }

    public void display() {             // عرض السجل
        System.out.println("  Recently viewed (stack, capacity " + CAPACITY + "): " + count + " entr"
                + (count == 1 ? "y" : "ies") + ", most recent first");
        if (count == 0) {                                        // لو فاضي
            System.out.println("    (history is empty)");
            return;
        }
        for (int i = count - 1; i >= 0; i--) {   // من الآخر للأول (الأحدث الأول)
            System.out.println("    product #" + ids[i]);
        }
    }
}
