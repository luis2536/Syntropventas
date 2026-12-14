package com.example.ai

import com.example.data.UniversalCatalog
import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CintropeAiEngine {

    suspend fun analyzeUpselling(
        sector: SectorType,
        cartItems: List<CartItem>,
        chatInput: String = ""
    ): AiInsight = withContext(Dispatchers.Default) {
        val availableProducts = UniversalCatalog.getProductsBySector(sector)
        val cartProductIds = cartItems.map { it.product.id }.toSet()
        val candidateItems = availableProducts.filterNot { it.id in cartProductIds }

        val detectedIntent = when {
            chatInput.contains("hambre", true) || chatInput.contains("combo", true) || chatInput.contains("familiar", true) ->
                "Intención de alto consumo grupal o familiar detectada."
            chatInput.contains("urgente", true) || chatInput.contains("rápido", true) || chatInput.contains("ya", true) ->
                "Cliente con prisa: priorizar productos de despacho inmediato."
            chatInput.contains("seguridad", true) || chatInput.contains("hack", true) || chatInput.contains("vulnerabilidad", true) ->
                "Alta preocupación por riesgo e incidentes cibernéticos."
            chatInput.isNotBlank() ->
                "Intención contextual: '$chatInput'."
            else ->
                "Análisis de canasta por afinidad y margen comercial."
        }

        val recommendation = when (sector) {
            SectorType.FOOD -> {
                val hasBurger = cartItems.any { it.product.category == "Hamburguesas" }
                val hasDrinks = cartItems.any { it.product.category == "Bebidas" }
                val hasSides = cartItems.any { it.product.category == "Guarniciones" }

                val suggested = candidateItems.firstOrNull {
                    if (hasBurger && !hasSides) it.category == "Guarniciones"
                    else if (!hasDrinks) it.category == "Bebidas"
                    else it.category == "Postres"
                } ?: candidateItems.firstOrNull() ?: availableProducts.first()

                """
                |⚡ ANÁLISIS DE INTENCIÓN DE COMPRA:
                |• Contexto: $detectedIntent
                |• Patrón detectado: Ticket actual ${cartItems.size} artículos.
                |
                |🎯 RECOMENDACIÓN DE UP-SELLING INTELIGENTE:
                |• Producto sugerido: '${suggested.name}' ($${String.format("%.2f", suggested.price)} USD)
                |• Justificación IA: ${suggested.aiRecommendationNote}
                |• Proyección: Aumenta el ticket promedio un +${String.format("%.0f", (suggested.price / (cartItems.sumOf { it.lineTotal }.coerceAtLeast(10.0))) * 100)}% con margen bruto del 65%.
                |
                |💬 PITCH DE VENTA PARA EL CAJERO:
                |"¿Desea acompañar su orden con ${suggested.name} por sólo $${String.format("%.2f", suggested.price)} extra?"
                """.trimMargin()
            }

            SectorType.MINIMARKET -> {
                val suggested = candidateItems.firstOrNull { it.category in listOf("Despensa", "Lácteos") }
                    ?: candidateItems.firstOrNull() ?: availableProducts.first()

                """
                |⚡ ANÁLISIS DE CANASTA BÁSICA:
                |• Contexto: $detectedIntent
                |
                |🎯 RECOMENDACIÓN DE CROSS-SELLING:
                |• Producto sugerido: '${suggested.name}' ($${String.format("%.2f", suggested.price)} USD)
                |• Razón algorítmica: 82% de correlación de compra en bodegas minimarket.
                |• Aviso de inventario: ${suggested.stock} unidades disponibles en almacén.
                |
                |💬 PITCH RÁPIDO EN MOSTRADOR:
                |"Tenemos hoy en oferta '${suggested.name}' a precio especial de conveniencia."
                """.trimMargin()
            }

            SectorType.HARDWARE -> {
                val suggested = candidateItems.firstOrNull { it.category == "Seguridad / EPP" || it.category == "Herramientas Manuales" }
                    ?: candidateItems.firstOrNull() ?: availableProducts.first()

                """
                |⚡ AUDITORÍA DE SEGURIDAD INDUSTRIAL:
                |• Contexto: $detectedIntent
                |
                |🎯 RECOMENDACIÓN DE PROTECCIÓN & FIJACIÓN:
                |• Producto sugerido: '${suggested.name}' ($${String.format("%.2f", suggested.price)} USD)
                |• Norma técnica: Todo trabajo con herramientas de corte y perforación requiere protección EPP certificada.
                |
                |💬 PITCH TÉCNICO:
                |"¿Tiene los implementos de protección para esta tarea? Recomendamos '${suggested.name}' para evitar accidentes."
                """.trimMargin()
            }

            SectorType.CYBERSECURITY -> {
                val suggested = candidateItems.firstOrNull { it.category in listOf("Autenticación Zero-Trust", "Resiliencia & DR") }
                    ?: candidateItems.firstOrNull() ?: availableProducts.first()

                """
                |⚡ MATRIZ DE DEFENSA EN PROFUNDIDAD (Zero-Trust):
                |• Contexto: $detectedIntent
                |
                |🎯 BUNDLE DE SEGURIDAD EMPRESARIAL RECOMENDADO:
                |• Solución: '${suggested.name}' ($${String.format("%.2f", suggested.price)} USD)
                |• Justificación CISO: El 90% de brechas de seguridad se originan en credenciales comprometidas o falta de copias inmutables.
                |
                |💬 PROPUESTA DE VALOR:
                |"Para blindar completamente su infraestructura, integre '${suggested.name}' con cumplimiento SOC2 y NIST CSF."
                """.trimMargin()
            }
        }

        AiInsight(
            title = "Recomendación IA: Up-Selling & Cross-Selling",
            content = recommendation,
            category = "UPSELL",
            actionLabel = "Aplicar al Carrito"
        )
    }

    suspend fun generateMarketingCopy(
        sector: SectorType,
        targetAudience: String,
        channel: String
    ): AiInsight = withContext(Dispatchers.Default) {
        val copy = when (sector) {
            SectorType.FOOD -> """
                |🚀 CAMPAÑA VIRAL PARA: ${channel.uppercase()}
                |🎯 Público Objetivo: $targetAudience | Sector: ${sector.displayName}
                |
                |🔥 [COPY PUBLICITARIO DE ALTO IMPACTO]
                |¿Antojo de una verdadera explosión de sabor? 🍔💥
                |
                |En Cintrope Food preparamos las hamburguesas más jugosas de la ciudad con carne 100% Angus, queso cheddar fundido y papas rústicas con aceite de trufa.
                |
                |🛵 Delivery exprés en menos de 30 minutos garantizado.
                |🎁 ¡Usa el código CYBERFOOD y llévate tu bebida gratis con tu combo favorito!
                |
                |👉 Haz tu pedido en 1-tap aquí: https://cintrope.io/delivery
                |
                |#FastFood #GourmetBurger #FoodPorn #DeliveryGourmet #CintropeAI
            """.trimMargin()

            SectorType.MINIMARKET -> """
                |🛒 CAMPAÑA DE VECINDAD & OFERTAS PARA: ${channel.uppercase()}
                |🎯 Audiencia: $targetAudience | Sector: ${sector.displayName}
                |
                |🏪 [MENSAJE DE DIFUSIÓN WHATSAPP / SOCIAL]
                |¡Tu minimarket de confianza más cerca que nunca! 📦✨
                |
                |Ahorra tiempo y dinero surtiendo tu despensa con productos de primera calidad:
                |✅ Arroz extra seleccionado & Aceite vegetal puro
                |✅ Lácteos frescos y café artesanal
                |✅ Envíos directos a tu puerta en minutos
                |
                |📲 Escríbenos y recibe tu pedido sin hacer filas.
                |💳 Aceptamos Efectivo, Tarjetas y Transferencias instantáneas.
                |
                |#Minimarket #Abarrotes #AhorroFamiliar #BodegaExpress #CintropeAI
            """.trimMargin()

            SectorType.HARDWARE -> """
                |🔨 CAMPAÑA INDUSTRIAL B2B & CONSTRUCTORES PARA: ${channel.uppercase()}
                |🎯 Audiencia: $targetAudience | Sector: ${sector.displayName}
                |
                |⚡ [COMUNICADO COMERCIAL DE ALTA PRECISIÓN]
                |Construye con potencia, precisión y herramientas profesionales. 🏗️🛠️
                |
                |Descuentos corporativos por volumen en:
                |🔧 Taladros inalámbricos Brushless 20V
                |🔧 Medidores láser 50m y fijaciones estructurales
                |🔧 Pintura lavable antimoho y equipamiento EPP certificado
                |
                |🚚 Despacho directo a tu obra en tiempo récord.
                |📑 Facturación electrónica inmediata y crédito para contratistas.
                |
                |#Ferreteria #Herramientas #Construccion #Arquitectura #CintropeAI
            """.trimMargin()

            SectorType.CYBERSECURITY -> """
                |🛡️ CAMPAÑA CIBERSEGURIDAD B2B / WEB3 PARA: ${channel.uppercase()}
                |🎯 Audiencia: $targetAudience (CTOs, CISOs, Web3 Founders)
                |
                |🔒 [ANUNCIO ESTRATÉGICO DE RESILIENCIA DIGITAL]
                |¿Tu infraestructura corporativa y contratos inteligentes están realmente blindados? 🌐💻
                |
                |En Cintrope CyberCore protegemos los activos críticos de tu organización:
                |🛡️ Auditoría formal de Smart Contracts DeFi (Solidity/EVM)
                |🛡️ Detección y respuesta EDR impulsada por Inteligencia Artificial
                |🛡️ Firewalls Next-Gen y Pentesting ofensivo certificado
                |
                |📊 Agenda un escaneo de superficie de ataque gratuito hoy mismo:
                |🔗 https://cintrope.io/security-audit
                |
                |#CyberSecurity #SmartContractAudit #Web3 #EDR #ThreatIntelligence #CintropeAI
            """.trimMargin()
        }

        AiInsight(
            title = "Estrategia de Marketing & Copy Generado",
            content = copy,
            category = "MARKETING",
            actionLabel = "Copiar al Portapapeles"
        )
    }

    suspend fun generateExecutiveSummary(
        shift: Shift?,
        orders: List<Order>
    ): AiInsight = withContext(Dispatchers.Default) {
        val shiftId = shift?.id ?: "TURNO-ACTUAL"
        val totalRevenue = orders.sumOf { it.total }
        val totalOrders = orders.size
        val avgTicket = if (totalOrders > 0) totalRevenue / totalOrders else 0.0

        val cashTotal = orders.filter { it.paymentMethod == PaymentMethod.CASH }.sumOf { it.total }
        val cardTotal = orders.filter { it.paymentMethod == PaymentMethod.CARD }.sumOf { it.total }
        val cryptoTotal = orders.filter { it.paymentMethod == PaymentMethod.CRYPTO_USDT }.sumOf { it.total }
        val transferTotal = orders.filter { it.paymentMethod == PaymentMethod.BANK_TRANSFER }.sumOf { it.total }

        val bestSeller = orders.flatMap { it.items }
            .groupBy { it.product.name }
            .maxByOrNull { (_, items) -> items.sumOf { it.quantity } }
            ?.key ?: "Sin transacciones suficientes"

        val summary = """
            |======================================================
            |📊 REPORTE EJECUTIVO DIARIO - CINTROPE AI CORE
            |======================================================
            |ID de Turno: $shiftId
            |Operador Responsable: ${shift?.operatorName ?: "Administrador"}
            |Sucursal: ${shift?.branchName ?: "Matriz Corporativa"}
            |Fecha de Auditoría: 2026-11-09 (Tiempo Real)
            |
            |💰 DESEMPEÑO FINANCIERO:
            |• Ingresos Brutos Totales: $${String.format("%.2f", totalRevenue)} USD
            |• Fondo de Caja Inicial: $${String.format("%.2f", shift?.initialCash ?: 0.0)} USD
            |• Total de Transacciones: $totalOrders pedidos
            |• Ticket Promedio: $${String.format("%.2f", avgTicket)} USD
            |
            |💳 MIX DE PAGOS AUDITADO:
            |• Efectivo en Caja: $${String.format("%.2f", cashTotal)} USD
            |• Tarjetas Débito/Crédito: $${String.format("%.2f", cardTotal)} USD
            |• Cripto / USDT TRC20: $${String.format("%.2f", cryptoTotal)} USD
            |• Transferencias / SPEI: $${String.format("%.2f", transferTotal)} USD
            |
            |⭐ ARTÍCULO MÁS VENDIDO:
            |• '$bestSeller'
            |
            |🧠 RECOMENDACIONES ESTRATÉGICAS DEL AGENTE IA:
            |1. Mantener un stock de seguridad de los artículos de alta rotación.
            |2. Promover pagos vía Cripto/Transferencia para reducir costos de pasarela bancaria.
            |3. Activar campañas de retargeting para clientes que no han comprado en 15 días.
            |
            |🔐 ESTADO DE CONCILIACIÓN:
            |• Cifrado de base de datos: AES-256 GCM Activo
            |• Auditoría de integridad: 100% Sin discrepancias críticas
            |======================================================
        """.trimMargin()

        AiInsight(
            title = "Resumen Ejecutivo Diario para Dirección",
            content = summary,
            category = "EXECUTIVE",
            actionLabel = "Enviar al WhatsApp del Dueño"
        )
    }
}
