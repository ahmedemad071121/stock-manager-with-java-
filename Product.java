// بنعرف كلاس المنتج
public class Product {

    // رقم المنتج (ثابت ومينفعش يتغير بعد ما نكريته)
    private final int productId;   
    // اسم المنتج
    private String name;
    // قسم المنتج
    private String category;
    // سعر المنتج
    private int price;            
    // الكمية اللي موجودة في المخزن
    private int stock;            

    // الكونستراكتور (عشان لما نيجي نكريت منتج جديد نديله بياناته)
    public Product(int productId, String name, String category, int price, int stock) {
        // لو السعر صفر أو بالسالب
        if (price <= 0) {
            // طلع إيرور وقوله إن السعر لازم يكون موجب
            throw new IllegalArgumentException("السعر لازم يكون رقم موجب");
        }
        // لو الكمية بالسالب
        if (stock < 0) {
            // طلع إيرور وقوله إن المخزون مينفعش يبقى بالسالب
            throw new IllegalArgumentException("الكمية مينفعش تكون بالسالب");
        }
        // خزن رقم المنتج
        this.productId = productId;
        // خزن اسم المنتج
        this.name = name;
        // خزن القسم
        this.category = category;
        // خزن السعر
        this.price = price;
        // خزن الكمية
        this.stock = stock;
    }

    // دالة بترجع رقم المنتج
    public int getProductId() {
        // رجع الرقم
        return productId;
    }

    // دالة بترجع اسم المنتج
    public String getName() {
        // رجع الاسم
        return name;
    }

    // دالة بترجع قسم المنتج
    public String getCategory() {
        // رجع القسم
        return category;
    }

    // دالة بترجع سعر المنتج
    public int getPrice() {
        // رجع السعر
        return price;
    }

    // دالة بترجع الكمية اللي في المخزن
    public int getStock() {
        // رجع الكمية
        return stock;
    }

    // دالة بتقولنا هل المنتج خلص من المخزن ولا لسه فيه
    public boolean isOutOfStock() {
        // لو الكمية بقت صفر يبقى رجع (صح)
        return stock == 0;
    }

    // دالة عشان نغير سعر المنتج
    public void setPrice(int newPrice) {
        // لو السعر الجديد صفر أو بالسالب
        if (newPrice <= 0) {
            // طلع إيرور إن السعر لازم يكون موجب
            throw new IllegalArgumentException("السعر لازم يكون رقم موجب");
        }
        // غير السعر القديم وحدثه بالجديد
        price = newPrice;
    }

    // دالة عشان نغير كمية المنتج في المخزن
    public void setStock(int newStock) {
        // لو الكمية الجديدة بالسالب
        if (newStock < 0) {
            // طلع إيرور
            throw new IllegalArgumentException("الكمية مينفعش تكون بالسالب");
        }
        // حدث الكمية القديمة بالجديدة
        stock = newStock;
    }

    // دالة بتخصم من المخزن (بتتنادي وقت ما العميل يخلص ويشتري)
    public void reserve(int amount) {
        // لو الكمية اللي هيشتريها صفر أو بالسالب
        if (amount <= 0) {
            // طلع إيرور
            throw new IllegalArgumentException("الكمية المطلوب حجزها لازم تكون أكبر من صفر");
        }
        // لو الكمية اللي هيشتريها أكبر من اللي في المخزن
        if (amount > stock) {
            // طلع إيرور إن المخزن هيبقى بالسالب
            throw new IllegalStateException("المخزن هيبقى أقل من صفر");
        }
        // اخصم الكمية اللي بيشتريها من المخزن
        stock -= amount;
    }

    // دالة بتعمل نص واحد بيوصف المنتج (بنستخدمها في الطباعة)
    public String oneLine() {
        // لو الكمية صفر، حط علامة بتقول إنه خلص من المخزن
        String flag = (stock == 0) ? "   [خلص من المخزن]" : "";
        // رجع النص منسق بكل بيانات المنتج
        return String.format("#%d  %-14s %-12s السعر=%5d  المخزن=%3d%s",
                productId, name, category, price, stock, flag);
    }

    // دالة بتطبع بيانات المنتج على الشاشة
    public void display() {
        // اطبع النص المنسق
        System.out.println("  " + oneLine());
    }
}
