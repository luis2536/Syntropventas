package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.CintropeAiEngine
import com.example.data.CintropeRepository
import com.example.data.UniversalCatalog
import com.example.model.AiInsight
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AiCoreScreen(
    onNavigateToPos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currentSector by CintropeRepository.currentSector.collectAsState()
    val cart by CintropeRepository.cart.collectAsState()
    val activeShift by CintropeRepository.activeShift.collectAsState()
    val orders by CintropeRepository.orders.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    // State for Tab 1: Upselling
    var chatSnippetInput by remember { mutableStateOf("Cliente preguntó por un combo familiar o algo para compartir con postre.") }
    var upsellResult by remember { mutableStateOf<AiInsight?>(null) }
    var isAnalyzingUpsell by remember { mutableStateOf(false) }

    // State for Tab 2: Marketing
    var targetAudienceInput by remember { mutableStateOf("Jóvenes y trabajadores que buscan rapidez y alta calidad") }
    var selectedChannel by remember { mutableStateOf("WhatsApp Business") }
    var marketingResult by remember { mutableStateOf<AiInsight?>(null) }
    var isGeneratingMarketing by remember { mutableStateOf(false) }

    // State for Tab 3: Executive Summary
    var executiveResult by remember { mutableStateOf<AiInsight?>(null) }
    var isGeneratingExecutive by remember { mutableStateOf(false) }

    fun copyToClipboard(text: String, label: String = "Cintrope AI") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copiado al portapapeles", Toast.LENGTH_SHORT).show()
    }

    fun shareViaWhatsApp(text: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(text)}")
            }
            context.startActivity(sendIntent)
        } catch (_: Exception) {
            val genericIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(genericIntent, "Compartir con"))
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
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 2: AGENTE INTELIGENTE IA CORE",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Motor Neuronal Cintrope AI",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CyberSurface,
                contentColor = NeonGreenPrimary,
                divider = { Divider(color = CyberCardBorder) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("UP-SELLING", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("MARKETING", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("RESUMEN", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // TAB 0: UPSELLING & INTENTION DETECTION
        if (selectedTab == 0) {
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
                        Text(
                            text = "DETECCIÓN DE INTENCIÓN DE COMPRA & UP-SELLING",
                            color = NeonGreenPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "El agente IA analiza los productos en el carrito actual (${cart.size} items) y las consultas del chat del cliente para sugerir adiciones de alto margen comercial.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        OutlinedTextField(
                            value = chatSnippetInput,
                            onValueChange = { chatSnippetInput = it },
                            label = { Text("Conversación o Intención del Cliente", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Button(
                            onClick = {
                                isAnalyzingUpsell = true
                                coroutineScope.launch {
                                    upsellResult = CintropeAiEngine.analyzeUpselling(
                                        sector = currentSector,
                                        cartItems = cart,
                                        chatInput = chatSnippetInput
                                    )
                                    isAnalyzingUpsell = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            enabled = !isAnalyzingUpsell,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreenPrimary,
                                contentColor = CyberBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isAnalyzingUpsell) {
                                CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ANALIZAR Y GENERAR UP-SELLING", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            if (upsellResult != null) {
                item {
                    val result = upsellResult!!
                    Surface(
                        color = CyberSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonGreenPrimary)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(result.title, color = NeonGreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("INTELIGENCIA ACTIVA", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }

                            Text(
                                text = result.content,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        // Auto-add recommended item
                                        val sectorProducts = UniversalCatalog.getProductsBySector(currentSector)
                                        val itemToAdd = sectorProducts.firstOrNull { result.content.contains(it.name) }
                                            ?: sectorProducts.first()
                                        CintropeRepository.addToCart(itemToAdd, 1)
                                        Toast.makeText(context, "'${itemToAdd.name}' agregado al carrito", Toast.LENGTH_SHORT).show()
                                        onNavigateToPos()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonGreenPrimary,
                                        contentColor = CyberBlack
                                    ),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AÑADIR AL CARRITO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { copyToClipboard(result.content) },
                                    border = BorderStroke(1.dp, CyberCardBorder),
                                    modifier = Modifier.height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 1: MARKETING CAMPAIGNS & COPYS
        if (selectedTab == 1) {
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
                        Text(
                            text = "GENERADOR DE ESTRATEGIAS DE MARKETING & COPYS",
                            color = NeonGreenPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = targetAudienceInput,
                            onValueChange = { targetAudienceInput = it },
                            label = { Text("Público Objetivo / Buyer Persona", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonGreenPrimary,
                                unfocusedBorderColor = CyberCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Text("Canal de Distribución Publicitaria:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("WhatsApp Business", "Instagram/TikTok", "Email Blasting").forEach { ch ->
                                val isChSelected = selectedChannel == ch
                                FilterChip(
                                    selected = isChSelected,
                                    onClick = { selectedChannel = ch },
                                    label = { Text(ch, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonGreenDark,
                                        selectedLabelColor = NeonGreenPrimary
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                isGeneratingMarketing = true
                                coroutineScope.launch {
                                    marketingResult = CintropeAiEngine.generateMarketingCopy(
                                        sector = currentSector,
                                        targetAudience = targetAudienceInput,
                                        channel = selectedChannel
                                    )
                                    isGeneratingMarketing = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            enabled = !isGeneratingMarketing,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isGeneratingMarketing) {
                                CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GENERAR CAMPAÑA Y COPY VIRAL", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            if (marketingResult != null) {
                item {
                    val result = marketingResult!!
                    Surface(
                        color = CyberSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberCyan)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(result.title, color = CyberCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = result.content,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { shareViaWhatsApp(result.content) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("DIFUNDIR EN WHATSAPP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { copyToClipboard(result.content) },
                                    border = BorderStroke(1.dp, CyberCardBorder),
                                    modifier = Modifier.height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 2: EXECUTIVE SUMMARY FOR CEO / ADMIN
        if (selectedTab == 2) {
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
                        Text(
                            text = "RESUMEN EJECUTIVO DIARIO PARA EL ADMINISTRADOR",
                            color = NeonGreenPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sintetiza las métricas operativas del turno activo (${activeShift?.id ?: "TURNO-ACTUAL"}), auditoría de ingresos, anomalías de stock y directrices estratégicas generadas por el agente inteligente.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        Button(
                            onClick = {
                                isGeneratingExecutive = true
                                coroutineScope.launch {
                                    executiveResult = CintropeAiEngine.generateExecutiveSummary(
                                        shift = activeShift,
                                        orders = orders
                                    )
                                    isGeneratingExecutive = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            enabled = !isGeneratingExecutive,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (isGeneratingExecutive) {
                                CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("REDACTAR INFORME EJECUTIVO DIARIO", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            if (executiveResult != null) {
                item {
                    val result = executiveResult!!
                    Surface(
                        color = CyberSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CyberAmber)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(result.title, color = CyberAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = result.content,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { shareViaWhatsApp(result.content) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreenPrimary, contentColor = CyberBlack),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ENVIAR AL DUEÑO POR WHATSAPP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { copyToClipboard(result.content) },
                                    border = BorderStroke(1.dp, CyberCardBorder),
                                    modifier = Modifier.height(44.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
