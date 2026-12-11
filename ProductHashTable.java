/**
 * Hash table for product-ID lookup: 11 buckets, separate chaining.
 * Buckets hold references to the same Product objects the BST holds.
 */
public class ProductHashTable {   // كلاس جدول التجزئة

    /** Fixed bucket count required by the spec, kept as a constant. */
    public static final int BUCKETS = 11;   // عدد الـ buckets = 11 (ثابت)

    private static final class Node {   // عقدة داخلية (private static)
        private Product product;        // مرجع للمنتج
        private Node next;              // مرجع للعقدة اللي بعدها (chain)

        Node(Product product) {         // constructor
            this.product = product;     // نخزّن المنتج (next = null تلقائيًا)
        }
    }

    private final Node[] buckets = new Node[BUCKETS];   // مصفوفة الـ buckets (كل عنصر = رأس chain)
    private int count;                                   // عدد المنتجات الكلي

    private int bucketOf(int productId) {   // دالة الـ hash: تحسب الـ bucket من الـ ID
        return productId % BUCKETS;         // باقي القسمة على 11
    }

    /** Inserts a product. Returns false when the ID is already present. */
    public boolean insert(Product product) {   // إضافة منتج
        if (product == null) {                  // حماية من null
            throw new IllegalArgumentException("cannot insert a null product");
        }
        int index = bucketOf(product.getProductId());   // نحسب الـ bucket
        for (Node current = buckets[index]; current != null; current = current.next) {   // لف على الـ chain
            if (current.product.getProductId() == product.getProductId()) {   // لو ID موجود
                return false;                       // نرفض الإضافة
            }
        }
        Node node = new Node(product);   // نعمل عقدة جديدة
        node.next = buckets[index];      // نربطها برأس الـ chain (إضافة في الأول)
        buckets[index] = node;           // نخليها هي الـ head الجديدة
        count++;                          // نزوّد العدد
        return true;                      // نجحت الإضافة
    }

    public Product get(int productId) {   // البحث بالـ ID
        int index = bucketOf(productId);   // نحسب الـ bucket
        for (Node current = buckets[index]; current != null; current = current.next) {   // لف على الـ chain
            if (current.product.getProductId() == productId) {   // لو لقيناه
                return current.product;                          // نرجّعه
            }
        }
        return null;   // مش موجود
    }

    public boolean contains(int productId) {   // هل موجود؟
        return get(productId) != null;          // نفس البحث، بترجّع boolean
    }

    public Product remove(int productId) {   // حذف منتج
        int index = bucketOf(productId);      // نحسب الـ bucket
        Node previous = null;                  // العقدة السابقة
        for (Node current = buckets[index]; current != null; current = current.next) {   // لف
            if (current.product.getProductId() == productId) {   // لو لقيناه
                if (previous == null) {                         // لو هو رأس الـ chain
                    buckets[index] = current.next;              // الـ head يبقى اللي بعده
                } else {                                         // لو في النص/الآخر
                    previous.next = current.next;                // نربط السابق باللي بعده
                }
                count--;                                         // قلّل العدد
                return current.product;                          // نرجّع المنتج المحذوف
            }
            previous = current;                                  // نحدّث السابق
        }
        return null;   // مش موجود
    }

    public int count() {   // getter للعدد
        return count;
    }

    public int bucketCount() {   // getter لعدد الـ buckets
        return BUCKETS;
    }

    /** Length of the longest chain, used by the dashboard. */
    public int longestChain() {   // أطول chain (للداشبورد)
        int longest = 0;          // أطول طول لحد الآن
        for (int i = 0; i < BUCKETS; i++) {   // لكل bucket
            int length = 0;                    // طول الـ chain الحالي
            for (Node current = buckets[i]; current != null; current = current.next) {   // لف
                length++;                      // زوّد الطول
            }
            if (length > longest) {            // لو أطول من اللي عندنا
                longest = length;              // نحدّثه
            }
        }
        return longest;
    }

    public void display() {   // عرض الجدول
        System.out.println("  Hash table: " + BUCKETS + " buckets, separate chaining, " + count + " product(s):");
        for (int i = 0; i < BUCKETS; i++) {              // لكل bucket
            System.out.print("    bucket " + i + ": ");
            if (buckets[i] == null) {                    // لو فاضي
                System.out.println("(empty)");
                continue;
            }
            StringBuilder line = new StringBuilder();    // نبني سطر العرض
            for (Node current = buckets[i]; current != null; current = current.next) {   // لف
                line.append("#").append(current.product.getProductId())
                        .append(" (").append(current.product.getName()).append(")");       // "#id (name)"
                if (current.next != null) {              // لو فيه عقدة بعدها
                    line.append(" -> ");                 // نضيف سهم
                }
            }
            System.out.println(line);                    // نطبع السطر
        }
    }
}
