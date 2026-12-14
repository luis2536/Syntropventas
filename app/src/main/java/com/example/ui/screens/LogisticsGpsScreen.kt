package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.model.Driver
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.TactileRadarMap
import com.example.ui.theme.*

@Composable
fun LogisticsGpsScreen(
    modifier: Modifier = Modifier
) {
    val drivers by CintropeRepository.drivers.collectAsState()
    val orders by CintropeRepository.orders.collectAsState()

    val deliveryOrders = remember(orders) {
        orders.filter { it.deliveryAddress.isNotBlank() || it.status == OrderStatus.ON_THE_WAY }
    }

    var selectedOrderForDriver by remember { mutableStateOf<Order?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 5: LOGÍSTICA & SEGUIMIENTO GPS",
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Despacho & Telemetría en Tiempo Real",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Radar Canvas Tactical Map
        item {
            TactileRadarMap(drivers = drivers, orders = deliveryOrders)
        }

        // Fleet Telemetry Section
        item {
            Text(
                text = "FLOTA DE REPARTIDORES & ESTADO OPERATIVO",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }

        items(drivers) { driver ->
            val isAvailable = driver.status.contains("Disponible")
            Surface(
                color = CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isAvailable) CyberCardBorder else CyberCyan.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (isAvailable) NeonGreenDark else CyberCyanDark,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = null,
                            tint = if (isAvailable) NeonGreenPrimary else CyberCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(driver.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = driver.status,
                                color = if (isAvailable) NeonGreenPrimary else CyberCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${driver.vehicle} • Tel: ${driver.phone}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "GPS: Lat ${String.format("%.4f", driver.lat)}, Lng ${String.format("%.4f", driver.lng)} • ${driver.completedDeliveries} entregas",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Deliveries Queue
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PEDIDOS CON DESPACHO A DOMICILIO",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "${deliveryOrders.size} activos",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (deliveryOrders.isEmpty()) {
            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay pedidos a domicilio pendientes. Al cobrar con dirección de entrega en el POS, aparecerán aquí para asignación GPS.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        items(deliveryOrders) { order ->
            val statusColor = Color(order.status.colorHex)
            val assignedDriver = drivers.firstOrNull { it.id == order.assignedDriverId }

            Surface(
                color = CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = order.id,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = order.status.displayName.uppercase(),
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cliente: ${order.customerName} (${order.customerPhone})",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "📍 Destino: ${if (order.deliveryAddress.isNotBlank()) order.deliveryAddress else "En mostrador"}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Coords GPS: (${String.format("%.4f", order.deliveryLat)}, ${String.format("%.4f", order.deliveryLng)}) • Total: $${String.format("%.2f", order.total)} USD",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    if (assignedDriver != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Repartidor Asignado: 🛵 ${assignedDriver.name}",
                            color = CyberCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action buttons to advance status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (order.status == OrderStatus.PREPARING) {
                            Button(
                                onClick = {
                                    val freeDriver = drivers.firstOrNull { it.status.contains("Disponible") } ?: drivers.first()
                                    CintropeRepository.assignDriverToOrder(order.id, freeDriver.id)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyan,
                                    contentColor = CyberBlack
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("DESPACHAR (EN CAMINO)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (order.status == OrderStatus.ON_THE_WAY) {
                            Button(
                                onClick = {
                                    CintropeRepository.updateOrderStatus(order.id, OrderStatus.DELIVERED)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonGreenPrimary,
                                    contentColor = CyberBlack
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("MARCAR COMO ENTREGADO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Surface(
                                color = NeonGreenDark,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.TaskAlt, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Entrega Completada Exitosamente", color = NeonGreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
