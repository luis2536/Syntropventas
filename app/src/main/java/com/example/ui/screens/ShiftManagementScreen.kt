package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.model.Shift
import com.example.ui.components.CyberStatCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ShiftManagementScreen(
    onNavigateToPos: () -> Unit,
    onNavigateToCashClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeShift by CintropeRepository.activeShift.collectAsState()
    val shiftHistory by CintropeRepository.shiftHistory.collectAsState()
    val currentSector by CintropeRepository.currentSector.collectAsState()

    var operatorInput by remember { mutableStateOf("Ing. Luis Gerardo Ramos") }
    var branchInput by remember { mutableStateOf("Sucursal Matriz Central (Terminal 01)") }
    var initialCashInput by remember { mutableStateOf("150.00") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = null,
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 3: APERTURA & CONTROL DE CAJA",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (activeShift != null) "Turno Operativo en Curso" else "Apertura Obligatoria de Turno",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (activeShift == null) {
            // Form to open shift
            item {
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "REGISTRO DE INICIO DE TURNO",
                            color = NeonGreenPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Para habilitar las operaciones de cobro en el POS táctil, registre el fondo de caja inicial y los datos del operador responsable.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        // Operator Name
                        OutlinedTextField(
                            value = operatorInput,
                            onValueChange = { operatorInput = it },
                            label = { Text("Nombre del Operador / Cajero", color = TextSecondary) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = NeonGreenPrimary)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Branch Name
                        OutlinedTextField(
                            value = branchInput,
                            onValueChange = { branchInput = it },
                            label = { Text("Sucursal / Terminal POS", color = TextSecondary) },
                            leadingIcon = {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = NeonGreenPrimary)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        // Initial Cash
                        OutlinedTextField(
                            value = initialCashInput,
                            onValueChange = { initialCashInput = it },
                            label = { Text("Fondo de Caja Inicial en Efectivo ($ USD)", color = TextSecondary) },
                            leadingIcon = {
                                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = NeonGreenPrimary)
                            },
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

                        if (validationError != null) {
                            Text(
                                text = validationError ?: "",
                                color = CyberRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                val cashAmount = initialCashInput.toDoubleOrNull()
                                if (operatorInput.isBlank()) {
                                    validationError = "Por favor ingrese el nombre del operador."
                                } else if (cashAmount == null || cashAmount < 0) {
                                    validationError = "Por favor ingrese un fondo de caja válido (>= 0.00)."
                                } else {
                                    validationError = null
                                    CintropeRepository.openShift(
                                        operator = operatorInput,
                                        branch = branchInput,
                                        initialCash = cashAmount
                                    )
                                    onNavigateToPos()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreenPrimary,
                                contentColor = CyberBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ABRIR TURNO Y GENERAR ID ÚNICO",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        } else {
            // Shift is OPEN
            val shift = activeShift!!
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            val openTimeStr = dateFormat.format(Date(shift.openingTimestamp))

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
                            Column {
                                Text(
                                    text = "ID DE TURNO FISCAL",
                                    color = TextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = shift.id,
                                    color = NeonGreenPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = "● ACTIVO",
                                color = NeonGreenPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .background(NeonGreenDark, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Divider(color = CyberCardBorder)

                        ShiftDetailRow(label = "Operador", value = shift.operatorName)
                        ShiftDetailRow(label = "Sucursal", value = shift.branchName)
                        ShiftDetailRow(label = "Sector Activo", value = currentSector.displayName)
                        ShiftDetailRow(label = "Apertura", value = openTimeStr)
                        ShiftDetailRow(
                            label = "Fondo Inicial en Caja",
                            value = "$${String.format("%.2f", shift.initialCash)} USD",
                            isHighlight = true
                        )
                    }
                }
            }

            // Financial Metrics of Current Shift
            item {
                Text(
                    text = "BALANCE DE VENTAS EN TIEMPO REAL",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CyberStatCard(
                        title = "Efectivo",
                        value = "$${String.format("%.2f", shift.cashSales)}",
                        icon = Icons.Default.AttachMoney,
                        accentColor = NeonGreenPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CyberStatCard(
                        title = "Tarjeta",
                        value = "$${String.format("%.2f", shift.cardSales)}",
                        icon = Icons.Default.CreditCard,
                        accentColor = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CyberStatCard(
                        title = "Cripto USDT",
                        value = "$${String.format("%.2f", shift.cryptoSales)}",
                        icon = Icons.Default.Token,
                        accentColor = CyberAmber,
                        modifier = Modifier.weight(1f)
                    )
                    CyberStatCard(
                        title = "Transferencias",
                        value = "$${String.format("%.2f", shift.transferSales)}",
                        icon = Icons.Default.AccountBalance,
                        accentColor = CyberPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    color = CyberSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "EFECTIVO TOTAL ESPERADO EN GAVETA",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$${String.format("%.2f", shift.expectedCashInDrawer)} USD",
                                color = NeonGreenPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            text = "Fondo + Ventas Cash",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onNavigateToPos,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreenPrimary,
                            contentColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("IR AL POS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onNavigateToCashClose,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, CyberRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CIERRE DE CAJA", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Shift History section
        if (shiftHistory.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "HISTORIAL DE TURNOS CERRADOS",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            items(shiftHistory.size) { index ->
                val pastShift = shiftHistory[index]
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberCardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = pastShift.id,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "CERRADO",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${pastShift.operatorName} • Total: $${String.format("%.2f", pastShift.totalRevenue)} USD",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftDetailRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = TextSecondary, fontSize = 12.sp)
        Text(
            text = value,
            color = if (isHighlight) NeonGreenPrimary else TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium,
            fontFamily = if (isHighlight) FontFamily.Monospace else FontFamily.Default
        )
    }
}
