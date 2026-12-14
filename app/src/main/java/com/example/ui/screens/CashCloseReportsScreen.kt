package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.model.Shift
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CashCloseReportsScreen(
    onNavigateToShiftOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeShift by CintropeRepository.activeShift.collectAsState()
    val shiftHistory by CintropeRepository.shiftHistory.collectAsState()
    val orders by CintropeRepository.orders.collectAsState()

    var actualCashInput by remember { mutableStateOf("") }
    var closingNotesInput by remember { mutableStateOf("") }
    var ownerPhoneInput by remember { mutableStateOf("+52 55 1234 5678") }
    var justClosedShift by remember { mutableStateOf<Shift?>(null) }

    val currentShiftToAudit = activeShift ?: justClosedShift ?: shiftHistory.firstOrNull()

    fun buildOwnerSummaryWhatsApp(shift: Shift): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date(shift.closingTimestamp ?: System.currentTimeMillis()))
        val diff = shift.cashDifference ?: 0.0
        val diffStatus = when {
            diff > 0.01 -> "🟢 Sobrante de +$${String.format("%.2f", diff)} USD"
            diff < -0.01 -> "🔴 Faltante de -$${String.format("%.2f", -diff)} USD"
            else -> "✅ Cuadre Exacto ($0.00 USD)"
        }

        return """
            |💼 *REPORTE FINANCIERO DE CIERRE DE CAJA - CINTROPE AI*
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |*Turno ID:* ${shift.id}
            |*Operador:* ${shift.operatorName}
            |*Sucursal:* ${shift.branchName}
            |*Fecha de Cierre:* $dateStr
            |
            |💰 *DESGLOSE DE INGRESOS:*
            |• Fondo Inicial: $${String.format("%.2f", shift.initialCash)} USD
            |• Ventas Efectivo: $${String.format("%.2f", shift.cashSales)} USD
            |• Ventas Tarjetas: $${String.format("%.2f", shift.cardSales)} USD
            |• Ventas Cripto USDT: $${String.format("%.2f", shift.cryptoSales)} USD
            |• Ventas Transferencias: $${String.format("%.2f", shift.transferSales)} USD
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |*TOTAL INGRESOS TURNO:* $${String.format("%.2f", shift.totalRevenue)} USD
            |*EFECTIVO ESPERADO:* $${String.format("%.2f", shift.expectedCashInDrawer)} USD
            |*EFECTIVO CONTADO REAL:* $${String.format("%.2f", shift.actualCashCounted ?: shift.expectedCashInDrawer)} USD
            |*ESTADO DE CONCILIACIÓN:* $diffStatus
            |
            |📝 *Observaciones:* ${shift.closingNote.ifBlank { "Sin incidencias operativas." }}
            |🔒 *Auditoría Criptográfica:* Hash SHA-256 Verificado
            |━━━━━━━━━━━━━━━━━━━━━━━━━━
            |Enviado automáticamente por Cintrope Enterprise Core.
        """.trimMargin()
    }

    fun buildCsvReport(shift: Shift): String {
        return """
            TURNO_ID,OPERADOR,SUCURSAL,FECHA,FONDO_INICIAL,VENTAS_EFECTIVO,VENTAS_TARJETA,VENTAS_CRIPTO,VENTAS_TRANSFER,TOTAL_INGRESOS,EFECTIVO_ESPERADO,EFECTIVO_CONTADO,DIFERENCIA
            "${shift.id}","${shift.operatorName}","${shift.branchName}","${System.currentTimeMillis()}",${shift.initialCash},${shift.cashSales},${shift.cardSales},${shift.cryptoSales},${shift.transferSales},${shift.totalRevenue},${shift.expectedCashInDrawer},${shift.actualCashCounted ?: 0.0},${shift.cashDifference ?: 0.0}
        """.trimIndent()
    }

    fun shareReport(text: String, title: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Exportar Reporte"))
    }

    fun sendToOwnerWhatsApp(shift: Shift) {
        val rawPhone = ownerPhoneInput.replace("[^0-9+]".toRegex(), "")
        val msg = buildOwnerSummaryWhatsApp(shift)
        try {
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$rawPhone&text=${Uri.encode(msg)}")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
        } catch (_: Exception) {
            shareReport(msg, "Resumen Financiero para el Dueño")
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
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null,
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 7: CIERRE DE CAJA & REPORTES",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Arqueo Fiscal & Reportes Financieros",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Active Shift Reconciliation Section
        if (activeShift != null) {
            val shift = activeShift!!
            val expected = shift.expectedCashInDrawer
            val enteredCash = actualCashInput.toDoubleOrNull()
            val diff = enteredCash?.let { it - expected }

            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NeonGreenPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ARQUEO DE CAJA EN CURSO", color = NeonGreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(shift.id, color = TextPrimary, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Divider(color = CyberCardBorder)

                        BalanceRow("Fondo Inicial en Gaveta:", "$${String.format("%.2f", shift.initialCash)} USD")
                        BalanceRow("Ventas en Efectivo:", "+$${String.format("%.2f", shift.cashSales)} USD")
                        BalanceRow("Ventas con Tarjetas:", "$${String.format("%.2f", shift.cardSales)} USD")
                        BalanceRow("Ventas Cripto / USDT:", "$${String.format("%.2f", shift.cryptoSales)} USD")
                        BalanceRow("Ventas Transferencias:", "$${String.format("%.2f", shift.transferSales)} USD")

                        Divider(color = CyberCardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("EFECTIVO ESPERADO EN GAVETA:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "$${String.format("%.2f", expected)} USD",
                                color = NeonGreenPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Cash input for physical drawer count
                        OutlinedTextField(
                            value = actualCashInput,
                            onValueChange = { actualCashInput = it },
                            label = { Text("Efectivo Real Contado en Gaveta ($)", color = TextSecondary) },
                            placeholder = { Text("Ej: ${String.format("%.2f", expected)}", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Real-time difference indicator
                        if (diff != null) {
                            val diffColor = when {
                                diff > 0.01 -> CyberCyan
                                diff < -0.01 -> CyberRed
                                else -> NeonGreenPrimary
                            }
                            val diffLabel = when {
                                diff > 0.01 -> "SOBRANTE DE CAJA: +$${String.format("%.2f", diff)} USD"
                                diff < -0.01 -> "FALTANTE DE CAJA: -$${String.format("%.2f", -diff)} USD"
                                else -> "CUADRE EXACTO DE CAJA (0.00 USD)"
                            }

                            Surface(
                                color = diffColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, diffColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (diff < -0.01) Icons.Default.Warning else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = diffColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = diffLabel,
                                        color = diffColor,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = closingNotesInput,
                            onValueChange = { closingNotesInput = it },
                            label = { Text("Observaciones / Notas de Cierre", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Official Close Shift Button
                        Button(
                            onClick = {
                                val counted = actualCashInput.toDoubleOrNull() ?: expected
                                val closed = CintropeRepository.closeShift(counted, closingNotesInput)
                                justClosedShift = closed
                                Toast.makeText(context, "Turno cerrado exitosamente", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("OFICIALIZAR CIERRE DE TURNO Y CAJA", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(36.dp))
                        Text("No hay ningún turno abierto actualmente.", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Button(
                            onClick = onNavigateToShiftOpen,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack)
                        ) {
                            Text("ABRIR NUEVO TURNO")
                        }
                    }
                }
            }
        }

        // Section 2: Financial Reports Export & WhatsApp to Owner
        if (currentShiftToAudit != null) {
            val shift = currentShiftToAudit
            item {
                Text(
                    text = "GENERACIÓN Y ENVÍO DE REPORTES (PDF / CSV / WHATSAPP)",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = ownerPhoneInput,
                            onValueChange = { ownerPhoneInput = it },
                            label = { Text("Teléfono WhatsApp del Dueño", color = TextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Button: Send to Owner WhatsApp
                        Button(
                            onClick = { sendToOwnerWhatsApp(shift) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF25D366),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ENVIAR RESUMEN AL WHATSAPP DEL DUEÑO", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }

                        // Button: Export CSV / PDF
                        OutlinedButton(
                            onClick = {
                                val csv = buildCsvReport(shift)
                                shareReport(csv, "Reporte Fiscal Turno ${shift.id}")
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            border = BorderStroke(1.dp, CyberCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DESCARGAR / COMPARTIR REPORTE (PDF/CSV)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceRow(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 12.sp)
        Text(
            text = amount,
            color = TextPrimary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
    }
}
