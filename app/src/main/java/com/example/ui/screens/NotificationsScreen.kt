package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.model.NotificationAlert
import com.example.model.Order
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val orders by CintropeRepository.orders.collectAsState()
    val notifications by CintropeRepository.notifications.collectAsState()
    val activeShift by CintropeRepository.activeShift.collectAsState()

    var selectedOrder by remember(orders) {
        mutableStateOf(orders.firstOrNull())
    }

    fun buildWhatsAppInvoiceMessage(order: Order): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date(order.timestamp))
        val itemsText = order.items.joinToString("\n") {
            "• ${it.product.name} (x${it.quantity}) - $${String.format("%.2f", it.lineTotal)} USD"
        }

        return """
            |🧾 *COMPROBANTE FISCAL DIGITAL - CINTROPE AI CORE*
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |*N° Factura:* ${order.id}
            |*Fecha:* $dateStr
            |*Cliente:* ${order.customerName}
            |*Método de Pago:* ${order.paymentMethod.displayName}
            |
            |*DETALLE DE COMPRA:*
            |$itemsText
            |
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |*Subtotal:* $${String.format("%.2f", order.subtotal)} USD
            |*IVA (${order.taxRatePercent.toInt()}%):* $${String.format("%.2f", order.taxAmount)} USD
            |*TOTAL PAGADO:* $${String.format("%.2f", order.total)} USD
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |🔒 *Seguridad:* Cifrado de Transacción AES-256 GCM
            |🌐 *Verificar en Línea:* https://cintrope.io/verify/${order.id}
            |
            |¡Gracias por su preferencia! 🚀
        """.trimMargin()
    }

    fun sendInvoiceWhatsApp(order: Order) {
        val rawPhone = order.customerPhone.replace("[^0-9+]".toRegex(), "")
        val message = buildWhatsAppInvoiceMessage(order)
        try {
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$rawPhone&text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (_: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Enviar Factura"))
        }
    }

    fun sendInvoiceEmail(order: Order) {
        val subject = "Factura Digital Fiscal ${order.id} - Cintrope AI Core"
        val body = buildWhatsAppInvoiceMessage(order)
        try {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            context.startActivity(emailIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "No hay cliente de correo configurado", Toast.LENGTH_SHORT).show()
        }
    }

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
                        .background(NeonGreenPrimary.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 6: NOTIFICACIONES INTELIGENTES",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Facturación WhatsApp & Alertas Push IA",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Section 1: Automated Invoicing
        item {
            Text(
                text = "1. DESPACHO DE FACTURAS DIGITALES Y RECIBOS",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }

        if (selectedOrder != null) {
            val order = selectedOrder!!
            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.id,
                                color = NeonGreenPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "$${String.format("%.2f", order.total)} USD",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text("Destinatario: ${order.customerName} (${order.customerPhone})", color = TextSecondary, fontSize = 12.sp)
                        Text("Método de Pago: ${order.paymentMethod.displayName}", color = TextMuted, fontSize = 11.sp)

                        Divider(color = CyberCardBorder)

                        // Action Buttons: WhatsApp & Email
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { sendInvoiceWhatsApp(order) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF25D366),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ENVIAR WHATSAPP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { sendInvoiceEmail(order) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCyanDark,
                                    contentColor = CyberCyan
                                ),
                                border = BorderStroke(1.dp, CyberCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ENVIAR CORREO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section 2: AI Push Alerts
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. MONITOR DE ALERTAS PUSH INTELIGENTES (IA)",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                TextButton(
                    onClick = {
                        CintropeRepository.addNotification(
                            title = "Simulación: Alerta Push Stock",
                            message = "El agente IA detectó un aumento súbito de demanda. Rotación proyectada: 2.5 horas.",
                            severity = "WARNING",
                            type = "STOCK"
                        )
                        Toast.makeText(context, "Alerta Push IA generada", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("+ Simular Alerta", color = NeonGreenPrimary, fontSize = 11.sp)
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay alertas push pendientes. El sistema opera en condiciones óptimas.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        items(notifications) { alert ->
            val severityColor = when (alert.severity) {
                "CRITICAL" -> CyberRed
                "WARNING" -> CyberAmber
                else -> CyberCyan
            }

            Surface(
                color = CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, severityColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(severityColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (alert.type) {
                                "STOCK" -> Icons.Default.Warning
                                "SHIFT" -> Icons.Default.LockClock
                                else -> Icons.Default.Lightbulb
                            },
                            contentDescription = null,
                            tint = severityColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(alert.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = { CintropeRepository.dismissNotification(alert.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(alert.message, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}
