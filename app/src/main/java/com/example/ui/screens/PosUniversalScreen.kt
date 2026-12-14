package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.data.UniversalCatalog
import com.example.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosUniversalScreen(
    onNavigateToAiUpsell: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentSector by CintropeRepository.currentSector.collectAsState()
    val activeShift by CintropeRepository.activeShift.collectAsState()
    val cart by CintropeRepository.cart.collectAsState()
    val taxRate by CintropeRepository.taxRatePercent.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var showBarcodeModal by remember { mutableStateOf(false) }
    var barcodeInput by remember { mutableStateOf("") }
    var showCartSheet by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var completedOrder by remember { mutableStateOf<Order?>(null) }

    val products = remember(currentSector) {
        UniversalCatalog.getProductsBySector(currentSector)
    }

    val categories = remember(products) {
        listOf("Todos") + products.map { it.category }.distinct()
    }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val matchesCategory = selectedCategory == "Todos" || product.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                    product.name.contains(searchQuery, ignoreCase = true) ||
                    product.sku.contains(searchQuery, ignoreCase = true) ||
                    product.barcode.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    fun triggerVibration() {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(40)
            }
        } catch (_: Exception) {}
    }

    val cartTotalCount = cart.sumOf { it.quantity }
    val cartSubtotal = cart.sumOf { it.lineTotal }
    val cartTax = cartSubtotal * (taxRate / 100.0)
    val cartGrandTotal = cartSubtotal + cartTax

    Box(modifier = modifier.fillMaxSize().background(CyberBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search and Barcode Bar
            Surface(
                color = CyberSurface,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar producto, SKU o código...", color = TextMuted, fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = NeonGreenPrimary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Barcode scan button
                        Button(
                            onClick = { showBarcodeModal = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberSurfaceVariant,
                                contentColor = NeonGreenPrimary
                            ),
                            border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear", modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SCAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Categories Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = cat == selectedCategory
                            Surface(
                                modifier = Modifier.clickable { selectedCategory = cat },
                                color = if (isSelected) NeonGreenDark else CyberCardBorder,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSelected) NeonGreenPrimary else Color.Transparent)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) NeonGreenPrimary else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Products Catalog List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredProducts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron productos coincidentes.",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                items(filteredProducts) { product ->
                    val inCartQty = cart.firstOrNull { it.product.id == product.id }?.quantity ?: 0
                    val isCriticalStock = product.stock <= 4

                    Surface(
                        color = CyberSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (inCartQty > 0) NeonGreenPrimary.copy(alpha = 0.7f) else CyberCardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // SKU badge box
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(CyberSurfaceVariant, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = product.sku.take(4),
                                    color = CyberCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = product.name,
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCriticalStock) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "STOCK CRÍTICO (${product.stock})",
                                            color = CyberRed,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(CyberRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${product.category} • SKU: ${product.sku}",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$${String.format("%.2f", product.price)} USD",
                                    color = NeonGreenPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            // Add to cart button
                            if (inCartQty == 0) {
                                Button(
                                    onClick = {
                                        triggerVibration()
                                        CintropeRepository.addToCart(product, 1)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonGreenDark,
                                        contentColor = NeonGreenPrimary
                                    ),
                                    border = BorderStroke(1.dp, NeonGreenPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AGREGAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilledIconButton(
                                        onClick = {
                                            triggerVibration()
                                            CintropeRepository.updateCartQuantity(product.id, inCartQty - 1)
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = CyberCardBorder,
                                            contentColor = TextPrimary
                                        ),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Menos", modifier = Modifier.size(16.dp))
                                    }

                                    Text(
                                        text = "$inCartQty",
                                        color = NeonGreenPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )

                                    FilledIconButton(
                                        onClick = {
                                            triggerVibration()
                                            CintropeRepository.updateCartQuantity(product.id, inCartQty + 1)
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = NeonGreenPrimary,
                                            contentColor = CyberBlack
                                        ),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Más", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom padding for sticky cart bar
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // Sticky Bottom Cart Bar
        if (cart.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                color = CyberSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, NeonGreenPrimary),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.clickable { showCartSheet = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CARRITO ($cartTotalCount items)",
                                color = NeonGreenPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "▲ Ver", color = TextSecondary, fontSize = 10.sp)
                        }
                        Text(
                            text = "Total: $${String.format("%.2f", cartGrandTotal)} USD",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // AI Upsell recommendation button
                        OutlinedButton(
                            onClick = onNavigateToAiUpsell,
                            border = BorderStroke(1.dp, CyberCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("IA UPSELL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Checkout Button
                        Button(
                            onClick = { showCheckoutDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreenPrimary,
                                contentColor = CyberBlack
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("COBRAR", fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // Barcode Simulator Modal
        if (showBarcodeModal) {
            AlertDialog(
                onDismissRequest = { showBarcodeModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = NeonGreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LECTOR DE CÓDIGOS DE BARRA", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Ingrese el código de barras o seleccione un atajo táctico para simular escaneo instantáneo:",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = barcodeInput,
                            onValueChange = { barcodeInput = it },
                            placeholder = { Text("Ej: 770123456001", color = TextMuted) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Text("Atajos Rápidos de Escaneo:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        products.take(3).forEach { p ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        triggerVibration()
                                        CintropeRepository.addToCart(p, 1)
                                        showBarcodeModal = false
                                    },
                                color = CyberSurfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(p.name, color = TextPrimary, fontSize = 12.sp)
                                    Text(p.barcode, color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val matched = products.firstOrNull { it.barcode == barcodeInput || it.sku.equals(barcodeInput, true) }
                            if (matched != null) {
                                triggerVibration()
                                CintropeRepository.addToCart(matched, 1)
                                showBarcodeModal = false
                                barcodeInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack)
                    ) {
                        Text("PROCESAR")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showBarcodeModal = false }) {
                        Text("CANCELAR", color = TextMuted)
                    }
                },
                containerColor = CyberSurface
            )
        }

        // Cart Detailed Sheet Modal
        if (showCartSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCartSheet = false },
                containerColor = CyberSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DETALLE DE CARRITO", color = NeonGreenPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        TextButton(onClick = { CintropeRepository.clearCart() }) {
                            Text("Vaciar Carrito", color = CyberRed, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(cart) { item ->
                            Surface(
                                color = CyberBackground,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyberCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.product.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            "$${String.format("%.2f", item.product.price)} x ${item.quantity} = $${String.format("%.2f", item.lineTotal)} USD",
                                            color = NeonGreenPrimary,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { CintropeRepository.updateCartQuantity(item.product.id, item.quantity - 1) }) {
                                            Icon(Icons.Default.Remove, contentDescription = null, tint = TextMuted)
                                        }
                                        Text("${item.quantity}", color = TextPrimary, fontWeight = FontWeight.Bold)
                                        IconButton(onClick = { CintropeRepository.updateCartQuantity(item.product.id, item.quantity + 1) }) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = NeonGreenPrimary)
                                        }
                                        IconButton(onClick = { CintropeRepository.removeFromCart(item.product.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = CyberRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = CyberCardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Tax Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tasa de IVA Configurable:", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(0.0, 8.0, 16.0, 19.0).forEach { rate ->
                                val isRateSelected = taxRate == rate
                                Surface(
                                    modifier = Modifier.clickable { CintropeRepository.setTaxRate(rate) },
                                    color = if (isRateSelected) NeonGreenDark else CyberCardBorder,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${rate.toInt()}%",
                                        color = if (isRateSelected) NeonGreenPrimary else TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal:", color = TextSecondary, fontSize = 13.sp)
                        Text("$${String.format("%.2f", cartSubtotal)} USD", color = TextPrimary, fontFamily = FontFamily.Monospace)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Impuesto IVA (${taxRate.toInt()}%):", color = TextSecondary, fontSize = 13.sp)
                        Text("$${String.format("%.2f", cartTax)} USD", color = TextPrimary, fontFamily = FontFamily.Monospace)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL GENERAL:", color = NeonGreenPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Text(
                            "$${String.format("%.2f", cartGrandTotal)} USD",
                            color = NeonGreenPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showCartSheet = false
                            showCheckoutDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack)
                    ) {
                        Text("CONTINUAR AL COBRO", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Checkout & Payment Method Dialog
        if (showCheckoutDialog) {
            var selectedPayment by remember { mutableStateOf(PaymentMethod.CASH) }
            var clientName by remember { mutableStateOf("Cliente Mostrador") }
            var clientPhone by remember { mutableStateOf("+52 55 4912 3388") }
            var deliveryAddress by remember { mutableStateOf("") }
            var cashTendered by remember { mutableStateOf("${Math.ceil(cartGrandTotal)}") }

            AlertDialog(
                onDismissRequest = { showCheckoutDialog = false },
                title = {
                    Text(
                        "PASARELA DE PAGO & FACTURACIÓN",
                        color = NeonGreenPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Total a Pagar: $${String.format("%.2f", cartGrandTotal)} USD",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )

                        // Payment Methods Selector
                        Text("Selecciona Método de Pago:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        PaymentMethod.values().forEach { method ->
                            val isSelected = method == selectedPayment
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPayment = method },
                                color = if (isSelected) CyberSurfaceVariant else CyberBackground,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSelected) NeonGreenPrimary else CyberCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(method.displayName, color = if (isSelected) NeonGreenPrimary else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedPayment = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = NeonGreenPrimary)
                                    )
                                }
                            }
                        }

                        // If Cash, show change calculator
                        if (selectedPayment == PaymentMethod.CASH) {
                            OutlinedTextField(
                                value = cashTendered,
                                onValueChange = { cashTendered = it },
                                label = { Text("Efectivo Recibido ($)", color = TextSecondary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreenPrimary, focusedTextColor = TextPrimary)
                            )
                            val tenderedVal = cashTendered.toDoubleOrNull() ?: 0.0
                            val change = (tenderedVal - cartGrandTotal).coerceAtLeast(0.0)
                            Text(
                                text = "Cambio / Vuelto a entregar: $${String.format("%.2f", change)} USD",
                                color = CyberCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // If Crypto USDT, show TRC20 simulated hash
                        if (selectedPayment == PaymentMethod.CRYPTO_USDT) {
                            Surface(
                                color = CyberBackground,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyberAmber)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("RED USDT TRC20 (Zero-Knowledge):", color = CyberAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("TLy4jZ6Dq8kLw8Z...p9XoWq (Matriz)", color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                    Text("TXID Hash simulado listo para verificación", color = TextMuted, fontSize = 9.sp)
                                }
                            }
                        }

                        // Client Details
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = { Text("Nombre del Cliente", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = clientPhone,
                            onValueChange = { clientPhone = it },
                            label = { Text("Teléfono WhatsApp (+código)", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Dirección Entrega (Opcional - GPS)", color = TextSecondary) },
                            placeholder = { Text("Dejar vacío si es en mostrador", color = TextMuted) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val order = CintropeRepository.processCheckout(
                                paymentMethod = selectedPayment,
                                customerName = clientName,
                                customerPhone = clientPhone,
                                deliveryAddress = deliveryAddress
                            )
                            showCheckoutDialog = false
                            completedOrder = order
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack)
                    ) {
                        Text("EMITIR FACTURA Y COBRAR", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCheckoutDialog = false }) {
                        Text("CANCELAR", color = TextMuted)
                    }
                },
                containerColor = CyberSurface
            )
        }

        // Invoice Confirmation Dialog with WhatsApp / Email share
        if (completedOrder != null) {
            val order = completedOrder!!
            AlertDialog(
                onDismissRequest = { completedOrder = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("¡FACTURA EMITIDA!", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Comprobante Fiscal: ${order.id}",
                            color = NeonGreenPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("Cliente: ${order.customerName} (${order.customerPhone})", color = TextPrimary, fontSize = 12.sp)
                        Text("Método: ${order.paymentMethod.displayName}", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            "Total Pagado: $${String.format("%.2f", order.total)} USD",
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp
                        )
                        if (order.deliveryAddress.isNotBlank()) {
                            Text("🚚 Enrutado a Logística GPS para despacho a domicilio.", color = CyberCyan, fontSize = 11.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { completedOrder = null },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack)
                    ) {
                        Text("LISTO")
                    }
                },
                containerColor = CyberSurface
            )
        }
    }
}
