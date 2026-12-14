package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object CintropeRepository {

    // === Tenant & Session State ===
    private val _currentSector = MutableStateFlow(SectorType.FOOD)
    val currentSector: StateFlow<SectorType> = _currentSector.asStateFlow()

    private val _currentRole = MutableStateFlow(UserRole.ADMIN)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _activeShift = MutableStateFlow<Shift?>(null)
    val activeShift: StateFlow<Shift?> = _activeShift.asStateFlow()

    private val _shiftHistory = MutableStateFlow<List<Shift>>(emptyList())
    val shiftHistory: StateFlow<List<Shift>> = _shiftHistory.asStateFlow()

    // === Cart State ===
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _taxRatePercent = MutableStateFlow(16.0) // 16% IVA standard
    val taxRatePercent: StateFlow<Double> = _taxRatePercent.asStateFlow()

    // === Orders & Logistics ===
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _drivers = MutableStateFlow<List<Driver>>(emptyList())
    val drivers: StateFlow<List<Driver>> = _drivers.asStateFlow()

    // === Notifications & Alerts ===
    private val _notifications = MutableStateFlow<List<NotificationAlert>>(emptyList())
    val notifications: StateFlow<List<NotificationAlert>> = _notifications.asStateFlow()

    init {
        // Pre-populate with realistic initial state
        initInitialDrivers()
        initInitialNotifications()
        // Auto-open an initial demo shift so user can start testing immediately
        val initialShift = Shift(
            id = "TURNO-2026-X77A",
            operatorName = "Ing. Luis Gerardo Ramos",
            branchName = "Sucursal Matrix Central (Alpha 01)",
            sector = SectorType.FOOD,
            openingTimestamp = System.currentTimeMillis() - (3 * 3600 * 1000L), // 3 hours ago
            initialCash = 150.00,
            status = ShiftStatus.OPEN,
            cashSales = 48.50,
            cardSales = 85.00,
            cryptoSales = 35.00,
            transferSales = 22.00
        )
        _activeShift.value = initialShift

        // Initial sample orders
        val sampleFood = UniversalCatalog.getProductsBySector(SectorType.FOOD)
        val initialOrder = Order(
            id = "FAC-2026-0891",
            timestamp = System.currentTimeMillis() - (45 * 60 * 1000L),
            items = listOf(
                CartItem(sampleFood[0], 2), // 2 Hamburguesas
                CartItem(sampleFood[3], 2), // 2 Papas
                CartItem(sampleFood[4], 2)  // 2 Refrescos
            ),
            subtotal = 33.00,
            taxRatePercent = 16.0,
            taxAmount = 5.28,
            discountAmount = 0.0,
            total = 38.28,
            paymentMethod = PaymentMethod.CARD,
            status = OrderStatus.ON_THE_WAY,
            customerName = "Dra. Sofía Mendoza",
            customerPhone = "+52 55 4912 3388",
            deliveryAddress = "Av. Paseo de la Reforma 222, Piso 14",
            deliveryLat = 19.4295,
            deliveryLng = -99.1623,
            assignedDriverId = "DRV-01",
            sector = SectorType.FOOD,
            shiftId = "TURNO-2026-X77A"
        )
        _orders.value = listOf(initialOrder)
    }

    private fun initInitialDrivers() {
        _drivers.value = listOf(
            Driver(
                id = "DRV-01",
                name = "Alex 'Flash' Motorizado",
                phone = "+52 55 9811 2233",
                vehicle = "Yamaha FZ 2.0 (Cyber Black)",
                lat = 19.4312,
                lng = -99.1601,
                status = "En Ruta (Orden #FAC-0891)",
                completedDeliveries = 18
            ),
            Driver(
                id = "DRV-02",
                name = "Carlos 'Radar' Courier",
                phone = "+52 55 7766 5544",
                vehicle = "Scooter Eléctrico Niu NQi",
                lat = 19.4245,
                lng = -99.1678,
                status = "Disponible",
                completedDeliveries = 24
            ),
            Driver(
                id = "DRV-03",
                name = "Elena 'Apex' Delivery",
                phone = "+52 55 3322 1100",
                vehicle = "Honda Cargo 150",
                lat = 19.4360,
                lng = -99.1550,
                status = "Disponible",
                completedDeliveries = 31
            )
        )
    }

    private fun initInitialNotifications() {
        _notifications.value = listOf(
            NotificationAlert(
                id = "ALT-01",
                timestamp = System.currentTimeMillis() - (10 * 60 * 1000L),
                title = "Alerta IA: Stock Crítico Detectado",
                message = "El producto 'Detergente Concentrado 2L' y 'Pintura Látex Balde' tienen 4 unidades o menos.",
                severity = "WARNING",
                type = "STOCK"
            ),
            NotificationAlert(
                id = "ALT-02",
                timestamp = System.currentTimeMillis() - (25 * 60 * 1000L),
                title = "Oportunidad de Up-Selling IA",
                message = "El 78% de clientes que compran Hamburguesas aceptan Papas Trufadas si se ofrece en POS.",
                severity = "INFO",
                type = "IA_OPPORTUNITY"
            ),
            NotificationAlert(
                id = "ALT-03",
                timestamp = System.currentTimeMillis() - (90 * 60 * 1000L),
                title = "Auditoría de Turno Activo",
                message = "Turno TURNO-2026-X77A operando normalmente. Balance proyectado en efectivo: $198.50 USD.",
                severity = "INFO",
                type = "SHIFT"
            )
        )
    }

    // === Tenant / Role Actions ===
    fun setSector(sector: SectorType) {
        _currentSector.value = sector
        _cart.value = emptyList() // clear cart when switching tenant domain
    }

    fun setRole(role: UserRole) {
        _currentRole.value = role
    }

    fun setTaxRate(rate: Double) {
        _taxRatePercent.value = rate
    }

    // === Shift Actions (Module 3 & 7) ===
    fun openShift(operator: String, branch: String, initialCash: Double): Shift {
        val newId = "TURNO-2026-" + UUID.randomUUID().toString().take(6).uppercase()
        val shift = Shift(
            id = newId,
            operatorName = operator.ifBlank { "Operador POS" },
            branchName = branch.ifBlank { "Sucursal Principal" },
            sector = _currentSector.value,
            openingTimestamp = System.currentTimeMillis(),
            initialCash = initialCash,
            status = ShiftStatus.OPEN
        )
        _activeShift.value = shift
        addNotification(
            title = "Apertura de Turno Exitosa",
            message = "Turno $newId registrado por ${shift.operatorName} con fondo inicial de $${String.format("%.2f", initialCash)}.",
            severity = "INFO",
            type = "SHIFT"
        )
        return shift
    }

    fun closeShift(actualCash: Double, note: String): Shift? {
        val current = _activeShift.value ?: return null
        val closed = current.copy(
            closingTimestamp = System.currentTimeMillis(),
            status = ShiftStatus.CLOSED,
            actualCashCounted = actualCash,
            closingNote = note
        )
        _activeShift.value = null
        _shiftHistory.value = listOf(closed) + _shiftHistory.value

        val diff = closed.cashDifference ?: 0.0
        val diffText = when {
            diff > 0.01 -> "Sobrante de +$${String.format("%.2f", diff)}"
            diff < -0.01 -> "Faltante de -$${String.format("%.2f", -diff)}"
            else -> "Cuadre Exacto ($0.00)"
        }

        addNotification(
            title = "Cierre de Caja Registrado",
            message = "Turno ${closed.id} cerrado. Total recaudado: $${String.format("%.2f", closed.totalRevenue)}. $diffText.",
            severity = if (diff < -0.01) "WARNING" else "INFO",
            type = "SHIFT"
        )
        return closed
    }

    // === Cart Actions (Module 4) ===
    fun addToCart(product: Product, qty: Int = 1) {
        val currentList = _cart.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            currentList[existingIndex] = existing.copy(quantity = existing.quantity + qty)
        } else {
            currentList.add(CartItem(product = product, quantity = qty))
        }
        _cart.value = currentList
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        if (newQty <= 0) {
            removeFromCart(productId)
            return
        }
        _cart.value = _cart.value.map {
            if (it.product.id == productId) it.copy(quantity = newQty) else it
        }
    }

    fun removeFromCart(productId: String) {
        _cart.value = _cart.value.filterNot { it.product.id == productId }
    }

    fun setCartItemDiscount(productId: String, discountPct: Double) {
        _cart.value = _cart.value.map {
            if (it.product.id == productId) it.copy(discountPercent = discountPct) else it
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    // === Checkout & Order Creation (Module 4, 5, 6) ===
    fun processCheckout(
        paymentMethod: PaymentMethod,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        assignedDriverId: String? = null
    ): Order? {
        val currentItems = _cart.value
        if (currentItems.isEmpty()) return null

        val subtotal = currentItems.sumOf { it.lineTotal }
        val taxRate = _taxRatePercent.value
        val taxAmount = subtotal * (taxRate / 100.0)
        val total = subtotal + taxAmount
        val orderId = "FAC-2026-" + (1000 + _orders.value.size + 1)
        val activeShiftId = _activeShift.value?.id ?: "TURNO-TEMP"

        val order = Order(
            id = orderId,
            timestamp = System.currentTimeMillis(),
            items = currentItems,
            subtotal = subtotal,
            taxRatePercent = taxRate,
            taxAmount = taxAmount,
            discountAmount = 0.0,
            total = total,
            paymentMethod = paymentMethod,
            status = if (deliveryAddress.isNotBlank()) OrderStatus.PREPARING else OrderStatus.DELIVERED,
            customerName = customerName.ifBlank { "Cliente Mostrador" },
            customerPhone = customerPhone.ifBlank { "+52 55 0000 0000" },
            deliveryAddress = deliveryAddress,
            deliveryLat = 19.4284 + (Math.random() - 0.5) * 0.02,
            deliveryLng = -99.1645 + (Math.random() - 0.5) * 0.02,
            assignedDriverId = assignedDriverId ?: _drivers.value.firstOrNull { it.status == "Disponible" }?.id,
            sector = _currentSector.value,
            shiftId = activeShiftId
        )

        // Update active shift sales
        _activeShift.value?.let { shift ->
            _activeShift.value = when (paymentMethod) {
                PaymentMethod.CASH -> shift.copy(cashSales = shift.cashSales + total)
                PaymentMethod.CARD -> shift.copy(cardSales = shift.cardSales + total)
                PaymentMethod.CRYPTO_USDT -> shift.copy(cryptoSales = shift.cryptoSales + total)
                PaymentMethod.BANK_TRANSFER -> shift.copy(transferSales = shift.transferSales + total)
            }
        }

        // Add to orders
        _orders.value = listOf(order) + _orders.value

        // Clear cart
        _cart.value = emptyList()

        // Push alert notification
        addNotification(
            title = "Venta Procesada ($orderId)",
            message = "Factura emitida por $${String.format("%.2f", total)} USD vía ${paymentMethod.displayName}.",
            severity = "INFO",
            type = "ORDER"
        )

        return order
    }

    // === Logistics Status Updates (Module 5) ===
    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        _orders.value = _orders.value.map {
            if (it.id == orderId) it.copy(status = newStatus) else it
        }
    }

    fun assignDriverToOrder(orderId: String, driverId: String) {
        _orders.value = _orders.value.map {
            if (it.id == orderId) it.copy(assignedDriverId = driverId, status = OrderStatus.ON_THE_WAY) else it
        }
        _drivers.value = _drivers.value.map {
            if (it.id == driverId) it.copy(status = "En Ruta ($orderId)") else it
        }
    }

    // === Notification Management (Module 6) ===
    fun addNotification(title: String, message: String, severity: String, type: String) {
        val alert = NotificationAlert(
            id = "ALT-" + UUID.randomUUID().toString().take(6).uppercase(),
            timestamp = System.currentTimeMillis(),
            title = title,
            message = message,
            severity = severity,
            type = type
        )
        _notifications.value = listOf(alert) + _notifications.value
    }

    fun dismissNotification(id: String) {
        _notifications.value = _notifications.value.filterNot { it.id == id }
    }
}
