// Nama    : Pudael Zikri
// NIM     : F1D02310088
// Kelas   : C
// Tugas   : Tugas Bonus - Sistem toko online

// ============================================================
// SEALED CLASS - OrderStatus
// Merepresentasikan semua kemungkinan status pesanan
// ============================================================
sealed class OrderStatus {//didefinisikan hanya di file ini saja
    object Pending    : OrderStatus()   // Pesanan baru dibuat
    object Processing : OrderStatus()   // Sedang diproses
    object Shipped    : OrderStatus()   // Sedang dikirim
    object Delivered  : OrderStatus()   // Sudah diterima
    object Cancelled  : OrderStatus()   // Dibatalkan

    // Fungsi untuk menampilkan status sebagai String
    fun label(): String = when (this) {//akan mengmbalikan nilai string sesuai kondisi yang sesuai
        is Pending    -> "Pending"
        is Processing -> "Processing"
        is Shipped    -> "Shipped"
        is Delivered  -> "Delivered"
        is Cancelled  -> "Cancelled"
    }
}

// ============================================================
// SEALED CLASS - PaymentMethod
// Merepresentasikan metode pembayaran yang tersedia
// ============================================================
sealed class PaymentMethod {
    object Cash                        : PaymentMethod()  // Tunai
    data class Transfer(val bank: String) : PaymentMethod()  // Transfer bank
    data class EWallet(val nama: String)  : PaymentMethod()  // Dompet digital

    // Fungsi untuk menampilkan metode pembayaran sebagai String
    fun label(): String = when (this) {
        is Cash          -> "Cash"
        is Transfer      -> "Transfer (${this.bank})"
        is EWallet       -> "E-Wallet (${this.nama})"
    }
}

interface Discountable {//Interface untuk produk yang bisa mendapatkan diskon
    fun hitungDiskon(harga: Double): Double  // Kembalikan nilai diskon
    fun hargaSetelahDiskon(harga: Double): Double = harga - hitungDiskon(harga)//implementasi default di interface
}

data class Produk(//menyimpan seluruh data produk
    val id: String,
    val nama: String,
    val harga: Double,
    val kategori: String,
    var stok: Int,
    val diskonPersen: Double = 0.0  // Diskon default 0%
) : Discountable {
    // Implementasi interface Discountable
    override fun hitungDiskon(harga: Double): Double = harga * (diskonPersen / 100)
}

data class CartItem(
    val produk: Produk,
    var jumlah: Int
) {
    // Hitung subtotal item ini (harga setelah diskon x jumlah)
    fun subtotal(): Double = produk.hargaSetelahDiskon(produk.harga) * jumlah
}

data class Customer(// Menyimpan data pelanggan, alamat bersifat nullable (opsional)
    val id: String,
    val nama: String,
    val email: String,
    val alamat: String? = null  // Nullable berarti alamat boleh kosong
)

data class Order(// Merepresentasikan satu pesanan yang telah di-checkout
    val id: String,
    val customer: Customer,
    val items: List<CartItem>,
    var status: OrderStatus,
    val paymentMethod: PaymentMethod,
    val totalHarga: Double
)

class ShoppingCart {// Mengelola keranjang belanja pelanggan
    // Mutable list untuk menyimpan item keranjang
    private val items = mutableListOf<CartItem>()

    // Tambah produk ke keranjang
    fun tambahProduk(produk: Produk, jumlah: Int = 1) {
        // Cek stok tersedia
        if (jumlah > produk.stok) {
            println("Stok tidak mencukupi! Stok tersedia: ${produk.stok}")
            return
        }
        // Jika produk sudah ada di keranjang, tambah jumlahnya
        val existing = items.find { it.produk.id == produk.id }
        if (existing != null) {
            existing.jumlah += jumlah
            println("Jumlah ${produk.nama} diperbarui menjadi ${existing.jumlah}")
        } else {
            items.add(CartItem(produk, jumlah))
            println("${produk.nama} x$jumlah ditambahkan ke keranjang")
        }
    }

    // Hapus produk dari keranjang berdasarkan id produk
    fun hapusProduk(produkId: String) {
        val item = items.find { it.produk.id == produkId }
        if (item != null) {
            items.remove(item)
            println(" ${item.produk.nama} dihapus dari keranjang")
        } else {
            println("Produk tidak ditemukan di keranjang")
        }
    }

    // Hitung total belanja - menggunakan Higher-Order Function
    // Parameter discountCalculator adalah lambda untuk diskon tambahan
    fun hitungTotal(discountCalculator: (Double) -> Double = { it }): Double {
        val subtotal = items.sumOf { it.subtotal() }
        return discountCalculator(subtotal)  // Terapkan diskon tambahan dari luar
    }

    // Tampilkan isi keranjang
    fun tampilkanKeranjang() {
        if (items.isEmpty()) {
            println("Keranjang kosong")
            return
        }
        println("\n===== KERANJANG BELANJA =====")
        items.forEachIndexed { i, item ->
            val diskon = if (item.produk.diskonPersen > 0)
                " (diskon ${item.produk.diskonPersen.toInt()}%)" else ""
            println("${i + 1}. ${item.produk.nama}$diskon")
            println("   Rp${"%.0f".format(item.produk.hargaSetelahDiskon(item.produk.harga))} x ${item.jumlah} = Rp${"%.0f".format(item.subtotal())}")
        }
        println("-----------------------------")
        println("Subtotal: Rp${"%.0f".format(hitungTotal())}")
    }

    // Kembalikan salinan list items (read-only dari luar)
    fun getItems(): List<CartItem> = items.toList()

    // Kosongkan keranjang setelah checkout
    fun kosongkan() = items.clear()

    fun isEmpty() = items.isEmpty()
}

class TokoOnline(val namaToko: String) {// Sistem utama toko online yang mengelola produk dan pesanan
    private val produkList  = mutableListOf<Produk>()   // Daftar semua produk
    private val orderList   = mutableListOf<Order>()    // Riwayat semua pesanan
    private var orderCounter = 1                         // Counter untuk ID order

    // Tambah produk ke katalog toko
    fun tambahProduk(produk: Produk) {
        produkList.add(produk)
    }

    // Tampilkan semua produk dengan Collection Operations
    fun tampilkanProduk() {
        println("\n===== KATALOG PRODUK $namaToko =====")
        println("%-6s %-20s %-12s %-15s %-6s %s".format(
            "ID", "Nama", "Harga", "Kategori", "Stok", "Diskon"
        ))
        println("-".repeat(70))
        // sortedBy → urutkan berdasarkan kategori dulu, lalu nama
        produkList.sortedWith(compareBy({ it.kategori }, { it.nama }))
            .forEach { p ->
                val diskon = if (p.diskonPersen > 0) "${p.diskonPersen.toInt()}%" else "-"
                println("%-6s %-20s %-12s %-15s %-6d %s".format(
                    p.id, p.nama, "Rp${"%.0f".format(p.harga)}", p.kategori, p.stok, diskon
                ))
            }
    }

    // Filter produk berdasarkan kategori - menggunakan Collection filter
    fun filterProdukByKategori(kategori: String): List<Produk> =
        produkList.filter { it.kategori.equals(kategori, ignoreCase = true) }

    // Cari produk berdasarkan nama (contains)
    fun cariProduk(keyword: String): List<Produk> =
        produkList.filter { it.nama.contains(keyword, ignoreCase = true) }

    // Grouping produk berdasarkan kategori - menggunakan Collection groupBy
    fun produkPerKategori(): Map<String, List<Produk>> =
        produkList.groupBy { it.kategori }

    // Tampilkan statistik produk
    fun tampilkanStatistikProduk() {
        println("\n===== STATISTIK PRODUK =====")
        val grupKategori = produkPerKategori()
        grupKategori.forEach { (kategori, produk) ->
            println("$kategori: ${produk.size} produk")
        }
        // Null safety: maxByOrNull bisa null jika list kosong
        val termahal  = produkList.maxByOrNull { it.harga }
        val termurah  = produkList.minByOrNull { it.harga }
        println("Produk Termahal : ${termahal?.nama ?: "N/A"} (Rp${"%.0f".format(termahal?.harga ?: 0.0)})")
        println("Produk Termurah : ${termurah?.nama ?: "N/A"} (Rp${"%.0f".format(termurah?.harga ?: 0.0)})")
    }

    // Proses checkout, Higher-Order Function untuk diskon tambahan
    fun checkout(
        customer: Customer,
        cart: ShoppingCart,
        paymentMethod: PaymentMethod,
        discountCalculator: (Double) -> Double = { it }  // Default: tidak ada diskon tambahan
    ): Order? {
        // Null safety check - keranjang tidak boleh kosong
        if (cart.isEmpty()) {
            println("Keranjang kosong, tidak bisa checkout!")
            return null
        }

        val total    = cart.hitungTotal(discountCalculator)
        val orderId  = "ORD${"%03d".format(orderCounter++)}"

        // Kurangi stok setiap produk yang dibeli
        cart.getItems().forEach { item ->
            val produk = produkList.find { it.id == item.produk.id }
            produk?.stok = (produk?.stok ?: 0) - item.jumlah
        }

        val order = Order(
            id            = orderId,
            customer      = customer,
            items         = cart.getItems(),
            status        = OrderStatus.Pending,
            paymentMethod = paymentMethod,
            totalHarga    = total
        )
        orderList.add(order)
        cart.kosongkan()  // Kosongkan keranjang setelah checkout

        println("\n===== CHECKOUT BERHASIL =====")
        tampilkanDetailOrder(order)
        return order
    }

    // Update status pesanan - menggunakan sealed class
    fun updateStatus(orderId: String, statusBaru: OrderStatus) {
        val order = orderList.find { it.id == orderId }
        if (order != null) {
            order.status = statusBaru
            println("Order $orderId diperbarui: ${statusBaru.label()}")
        } else {
            println("Order $orderId tidak ditemukan")
        }
    }

    // Tampilkan riwayat pesanan pelanggan tertentu
    fun riwayatPesanan(customerId: String) {
        // filter → ambil order milik customer ini saja
        val riwayat = orderList.filter { it.customer.id == customerId }
        println("\n===== RIWAYAT PESANAN =====")
        if (riwayat.isEmpty()) {
            println("Belum ada pesanan")
            return
        }
        riwayat.forEach { order ->
            println("${order.id} | ${order.status.label()} | Rp${"%.0f".format(order.totalHarga)} | ${order.paymentMethod.label()}")
        }
    }

    // Tampilkan detail satu pesanan
    fun tampilkanDetailOrder(order: Order) {
        println("Order ID    : ${order.id}")
        // Null safety: alamat customer mungkin null
        println("Customer    : ${order.customer.nama} (${order.customer.alamat ?: "Alamat belum diisi"})")
        println("Pembayaran  : ${order.paymentMethod.label()}")
        println("Status      : ${order.status.label()}")
        println("Items:")
        order.items.forEach { item ->
            println("  - ${item.produk.nama} x${item.jumlah} = Rp${"%.0f".format(item.subtotal())}")
        }
        println("Total       : Rp${"%.0f".format(order.totalHarga)}")
    }

    // Cari produk berdasarkan ID, kembalikan null jika tidak ada
    fun getProdukById(id: String): Produk? = produkList.find { it.id == id }
}

fun main() {
    println("    SISTEM TOKO ONLINE     ")

    val toko = TokoOnline("Toko Dael")

    toko.tambahProduk(Produk("P001", "Laptop Gaming",     15000000.0, "Elektronik", 5,  10.0))
    toko.tambahProduk(Produk("P002", "Mouse Wireless",      250000.0, "Elektronik", 20,  5.0))
    toko.tambahProduk(Produk("P003", "Mechanical Keyboard", 800000.0, "Elektronik", 15,  0.0))
    toko.tambahProduk(Produk("P004", "Monitor 24 inch",   3500000.0, "Elektronik", 8,  15.0))
    toko.tambahProduk(Produk("P005", "Kaos Polos",          120000.0, "Fashion",    50,  0.0))
    toko.tambahProduk(Produk("P006", "Celana Jeans",        350000.0, "Fashion",    30, 20.0))
    toko.tambahProduk(Produk("P007", "Sepatu Sneakers",     650000.0, "Fashion",    25,  0.0))
    toko.tambahProduk(Produk("P008", "Buku Kotlin",         180000.0, "Buku",       40,  0.0))
    toko.tambahProduk(Produk("P009", "Buku Clean Code",     220000.0, "Buku",       35, 10.0))
    toko.tambahProduk(Produk("P010", "Tas Laptop",          450000.0, "Aksesoris",  20,  5.0))

    toko.tampilkanProduk()

    toko.tampilkanStatistikProduk()

    println("\n===== PRODUK KATEGORI ELEKTRONIK =====")
    toko.filterProdukByKategori("Elektronik").forEach {
        println("- ${it.nama} | Rp${"%.0f".format(it.harga)}")
    }

    println("\n===== CARI PRODUK 'book/buku' =====")
    toko.cariProduk("buku").forEach {
        println("- ${it.nama}")
    }

    // customer1 memiliki alamat, customer2 tidak (null safety demo)
    val customer1 = Customer("C001", "Budi Santoso", "budi@email.com", "Jl. Merdeka No.10")
    val customer2 = Customer("C002", "Ani Wijaya",   "ani@email.com")  // Alamat null

    // --- Simulasi Belanja Customer 1 ---
    println("\n\n===== SIMULASI BELANJA: ${customer1.nama} =====")
    val cart1 = ShoppingCart()

    // Null safety: getProdukById bisa null, gunakan ?. dan ?: untuk handle
    toko.getProdukById("P001")?.let { cart1.tambahProduk(it, 1) }
    toko.getProdukById("P002")?.let { cart1.tambahProduk(it, 2) }
    toko.getProdukById("P008")?.let { cart1.tambahProduk(it, 1) }
    toko.getProdukById("P999")?.let { cart1.tambahProduk(it, 1) } ?: println("Produk P999 tidak ditemukan")

    cart1.tampilkanKeranjang()

    // Higher-Order Function: diskon tambahan 5% untuk member
    val diskonMember: (Double) -> Double = { total -> total * 0.95 }
    println("\nDiskon member 5% diterapkan!")

    val order1 = toko.checkout(
        customer          = customer1,
        cart              = cart1,
        paymentMethod     = PaymentMethod.Transfer("BCA"),
        discountCalculator = diskonMember  // Lambda diskon member
    )

    // --- Simulasi Belanja Customer 2 ---
    println("\n\n===== SIMULASI BELANJA: ${customer2.nama} =====")
    val cart2 = ShoppingCart()
    toko.getProdukById("P006")?.let { cart2.tambahProduk(it, 2) }
    toko.getProdukById("P010")?.let { cart2.tambahProduk(it, 1) }
    cart2.tampilkanKeranjang()

    // Higher-Order Function: diskon nominal Rp50.000
    val diskonNominal: (Double) -> Double = { total -> total - 50000 }
    println("\nVoucher diskon Rp50.000 diterapkan!")

    val order2 = toko.checkout(
        customer          = customer2,
        cart              = cart2,
        paymentMethod     = PaymentMethod.EWallet("GoPay"),
        discountCalculator = diskonNominal
    )

    // --- Update Status Pesanan ---
    println("\n===== UPDATE STATUS PESANAN =====")
    order1?.let {
        toko.updateStatus(it.id, OrderStatus.Processing)
        toko.updateStatus(it.id, OrderStatus.Shipped)
        toko.updateStatus(it.id, OrderStatus.Delivered)
    }
    order2?.let {
        toko.updateStatus(it.id, OrderStatus.Processing)
    }

    // --- Riwayat Pesanan ---
    println()
    toko.riwayatPesanan(customer1.id)
    toko.riwayatPesanan(customer2.id)

    // --- Grouping Produk per Kategori ---
    println("\n===== JUMLAH PRODUK PER KATEGORI =====")
    toko.produkPerKategori().forEach { (kategori, produk) ->
        println("$kategori : ${produk.size} produk")
    }

    println("\nProgram selesai.")
}