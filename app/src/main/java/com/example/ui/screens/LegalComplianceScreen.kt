package com.example.ui.screens

import android.content.Context
import android.content.Intent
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
import com.example.ui.theme.*

@Composable
fun LegalComplianceScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    fun shareLegalDoc(text: String, title: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Exportar Documento Legal"))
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
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "MÓDULO 8: LEGAL & COMPLIANCE",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Marco Jurídico B2B / B2C & Cifrado",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Compliance Verification Box
        item {
            Surface(
                color = CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = NeonGreenPrimary, modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = "ESTADO DE CUMPLIMIENTO REGULATORIO: ACTIVO",
                            color = NeonGreenPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Normas: GDPR, SOC2 Tipo II, NIST Cybersecurity Framework & PCI-DSS 4.0 Ready.",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "Huella Digital SHA-256: 7f8a91c24e5b6d...c419",
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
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
                    text = { Text("TÉRMINOS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("PRIVACIDAD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("EULA SAAS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // TAB 0: TÉRMINOS Y CONDICIONES DEL SERVICIO
        if (selectedTab == 0) {
            val termsText = """
                |TÉRMINOS Y CONDICIONES GENERALES DE USO - PLATAFORMA SAAS CINTROPE AI
                |Versión 4.2.0 - Vigencia Global 2026-2027
                |
                |1. OBJETO Y ALCANCE DEL CONTRATO:
                |El presente instrumento rige el acceso y uso de la plataforma modular "Cintrope AI-Enterprise SaaS Core", desarrollada para la administración inteligente de puntos de venta (POS), gestión de turnos fiscales, telemetría logística GPS, y orquestación de modelos de inteligencia artificial en entornos multi-tenant (Comida, Bodega, Ferretería y Ciberseguridad).
                |
                |2. ROLES, CREDENCIALES Y RESPONSABILIDAD MULTI-TENANT:
                |El Suscriptor (B2B o B2C) es el único custodio de las credenciales de acceso asignadas a los roles de Administrador, Cajero, Repartidor y Cliente. Cualquier transacción, cierre de caja o cobro procesado bajo sus credenciales se presume legítimo y no repudiable.
                |
                |3. DISPONIBILIDAD Y ACUERDO DE NIVEL DE SERVICIO (SLA 99.9%):
                |Cintrope garantiza una disponibilidad ininterrumpida de servicio del 99.9% mensual, excluyendo ventanas de mantenimiento preventivo previamente notificadas con 48 horas de anticipación.
                |
                |4. OPERACIONES DE PAGO Y DISPOSICIONES FISCALES:
                |La plataforma provee herramientas de cálculo de impuestos (IVA), emisión de recibos y pasarela multidivisa (Efectivo, Tarjetas, Criptoactivos USDT y Transferencias). El usuario asume la total responsabilidad por la declaración tributaria ante las autoridades fiscales de su jurisdicción.
                |
                |5. RESCISIÓN Y LIMITACIÓN DE RESPONSABILIDAD:
                |Cintrope no será responsable por lucro cesante, interrupciones externas de telecomunicaciones o pérdidas derivadas de un manejo negligente del arqueo de caja por parte de los operadores del Suscriptor.
            """.trimMargin()

            item {
                LegalDocumentCard(
                    title = "Términos y Condiciones del Servicio (SaaS Agreement)",
                    content = termsText,
                    onShare = { shareLegalDoc(termsText, "Términos y Condiciones Cintrope AI") }
                )
            }
        }

        // TAB 1: POLÍTICA DE PRIVACIDAD & CIFRADO AES-256
        if (selectedTab == 1) {
            val privacyText = """
                |POLÍTICA DE PRIVACIDAD, PROTECCIÓN DE DATOS Y CIFRADO CRIPTOGRÁFICO (AES-256)
                |Cintrope Security & Compliance Office
                |
                |1. PRINCIPIO DE ZERO-KNOWLEDGE Y MINIMIZACIÓN DE DATOS:
                |Cintrope aplica el principio de privacidad por diseño (Privacy by Design). No comercializamos, alquilamos ni transferimos a terceros los datos personales, números de WhatsApp, historiales de venta o coordenadas GPS de sus clientes.
                |
                |2. ESTÁNDARES CRIPTOGRÁFICOS DE CIFRADO:
                |• Datos en Tránsito: Todo el tráfico hacia los endpoints y servicios de IA viaja estrictamente cifrado bajo el protocolo TLS 1.3 con curvas elípticas Ed25519.
                |• Datos en Reposo: Las bases de datos locales y registros de transacciones se encuentran encriptados mediante el estándar de cifrado avanzado AES-256 en modo GCM (Galois/Counter Mode).
                |• Llaves de Encriptación: Las llaves maestras son gestionadas mediante almacenes criptográficos seguros (Android Keystore / Hardware Security Modules).
                |
                |3. TRATAMIENTO DE DATOS POR EL MOTOR DE INTELIGENCIA ARTIFICIAL:
                |Los modelos de inferencia y algoritmos de upselling procesan las conversaciones únicamente en memoria volátil de ejecución con el fin exclusivo de generar recomendaciones comerciales inmediatas. Ninguna conversación de clientes es utilizada para entrenar modelos públicos externos.
                |
                |4. DERECHOS ARCO (Acceso, Rectificación, Cancelación y Oposición):
                |El titular de los datos podrá solicitar en cualquier momento la exportación total o la purga irreversible de su información a través de los canales institucionales de compliance (compliance@cintrope.io).
            """.trimMargin()

            item {
                LegalDocumentCard(
                    title = "Política de Privacidad y Cifrado Militar AES-256",
                    content = privacyText,
                    onShare = { shareLegalDoc(privacyText, "Política de Privacidad Cintrope AI") }
                )
            }
        }

        // TAB 2: ACUERDO DE LICENCIA DE USUARIO FINAL (EULA)
        if (selectedTab == 2) {
            val eulaText = """
                |ACUERDO DE LICENCIA DE USUARIO FINAL SAAS (EULA)
                |Contrato de Licenciamiento No Exclusivo de Software Empresarial
                |
                |1. CONCESIÓN DE LICENCIA:
                |Cintrope otorga al Cliente una licencia no transferible, no sublicenciable y revocable para utilizar el software "Cintrope AI-Enterprise SaaS Core" en sus dispositivos autorizados de acuerdo con el plan de suscripción contratado.
                |
                |2. PROPIEDAD INTELECTUAL Y SECRETOS INDUSTRIALES:
                |Todos los derechos de autor, patentes, marcas registradas, código fuente, algoritmos heurísticos y arquitecturas de radar táctico pertenecen en su totalidad y de forma exclusiva a Cintrope Technologies Corp.
                |
                |3. RESTRICCIONES DE INGENIERÍA INVERSA:
                |Queda estrictamente prohibido descompilar, desensamblar, modificar o intentar extraer el código fuente del núcleo compilado, salvo en los componentes explícitamente licenciados bajo código abierto para ejecución en entornos locales.
                |
                |4. CLÁUSULA DE BLINDAJE JURÍDICO B2B Y B2C:
                |La aceptación tácita o expresa de este EULA al momento de iniciar sesión o abrir un turno de caja constituye una manifestación de consentimiento vinculante conforme a los tratados internacionales de comercio electrónico de la UNCITRAL.
            """.trimMargin()

            item {
                LegalDocumentCard(
                    title = "Acuerdo de Licencia de Usuario SaaS (EULA)",
                    content = eulaText,
                    onShare = { shareLegalDoc(eulaText, "EULA SaaS Cintrope AI") }
                )
            }
        }
    }
}

@Composable
private fun LegalDocumentCard(
    title: String,
    content: String,
    onShare: () -> Unit
) {
    Surface(
        color = CyberSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CyberCardBorder)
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
                Text(title, color = NeonGreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir", tint = CyberCyan, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                color = CyberBackground,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CyberCardBorder)
            ) {
                Text(
                    text = content,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = onShare,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanDark, contentColor = CyberCyan),
                border = BorderStroke(1.dp, CyberCyan),
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("EXPORTAR / DESCARGAR DOCUMENTO OFICIAL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
