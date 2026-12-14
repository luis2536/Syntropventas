package com.example.model

enum class SectorType(val displayName: String, val subtitle: String, val iconName: String) {
    FOOD("Comida / FastFood", "Gourmet, Burgers & Delivery", "Fastfood"),
    MINIMARKET("Bodega / Minimarket", "Abarrotes & Consumo Rápido", "Storefront"),
    HARDWARE("Ferretería / Industrial", "Materiales & Construcción", "Build"),
    CYBERSECURITY("Ciberseguridad Corporativa", "Auditoría Web3 & Cloud SaaS", "Security")
}

enum class UserRole(val displayName: String, val permissionsDesc: String, val badgeColorHex: Long) {
    ADMIN("Administrador General", "Acceso Total & Auditoría", 0xFF00FF66),
    CASHIER("Operador / Cajero", "Turnos, POS Táctil & Cobros", 0xFF38BDF8),
    DRIVER("Repartidor / GPS", "Rutas & Logística en Vivo", 0xFFF59E0B),
    CLIENT("Cliente Final", "Catálogo & Pedidos Digitales", 0xFFA855F7)
}

enum class PaymentMethod(val displayName: String, val iconCode: String) {
    CASH("Efectivo", "Cash"),
    CARD("Tarjeta Débito/Crédito", "CreditCard"),
    CRYPTO_USDT("Cripto / USDT TRC20", "Token"),
    BANK_TRANSFER("Transferencia / SPEI", "AccountBalance")
}

enum class OrderStatus(val displayName: String, val colorHex: Long) {
    PREPARING("En Preparación", 0xFFF59E0B),
    ON_THE_WAY("En Camino (GPS)", 0xFF38BDF8),
    DELIVERED("Entregado", 0xFF00FF66),
    CANCELLED("Cancelado", 0xFFFF4D4D)
}

data class Product(
    val id: String,
    val name: String,
    val sector: SectorType,
    val category: String,
    val price: Double,
    val cost: Double,
    val stock: Int,
    val sku: String,
    val barcode: String,
    val description: String,
    val aiRecommendationNote: String = ""
)

data class CartItem(
    val product: Product,
    val quantity: Int,
    val discountPercent: Double = 0.0
) {
    val unitPriceAfterDiscount: Double
        get() = product.price * (1.0 - (discountPercent / 100.0))

    val lineTotal: Double
        get() = unitPriceAfterDiscount * quantity
}

data class Order(
    val id: String,
    val timestamp: Long,
    val items: List<CartItem>,
    val subtotal: Double,
    val taxRatePercent: Double,
    val taxAmount: Double,
    val discountAmount: Double,
    val total: Double,
    val paymentMethod: PaymentMethod,
    val status: OrderStatus,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryLat: Double,
    val deliveryLng: Double,
    val assignedDriverId: String?,
    val sector: SectorType,
    val shiftId: String
)

enum class ShiftStatus {
    OPEN,
    CLOSED
}

data class Shift(
    val id: String,
    val operatorName: String,
    val branchName: String,
    val sector: SectorType,
    val openingTimestamp: Long,
    val initialCash: Double,
    val closingTimestamp: Long? = null,
    val status: ShiftStatus = ShiftStatus.OPEN,
    val cashSales: Double = 0.0,
    val cardSales: Double = 0.0,
    val cryptoSales: Double = 0.0,
    val transferSales: Double = 0.0,
    val actualCashCounted: Double? = null,
    val closingNote: String = ""
) {
    val totalRevenue: Double
        get() = cashSales + cardSales + cryptoSales + transferSales

    val expectedCashInDrawer: Double
        get() = initialCash + cashSales

    val cashDifference: Double?
        get() = actualCashCounted?.let { it - expectedCashInDrawer }
}

data class Driver(
    val id: String,
    val name: String,
    val phone: String,
    val vehicle: String,
    val lat: Double,
    val lng: Double,
    val status: String, // "Disponible", "En Ruta", "Descanso"
    val completedDeliveries: Int = 12
)

data class NotificationAlert(
    val id: String,
    val timestamp: Long,
    val title: String,
    val message: String,
    val severity: String, // "INFO", "WARNING", "CRITICAL"
    val type: String // "STOCK", "SHIFT", "IA_OPPORTUNITY"
)

data class AiInsight(
    val title: String,
    val content: String,
    val category: String, // "UPSELL", "MARKETING", "EXECUTIVE"
    val timestamp: Long = System.currentTimeMillis(),
    val actionLabel: String? = null
)
