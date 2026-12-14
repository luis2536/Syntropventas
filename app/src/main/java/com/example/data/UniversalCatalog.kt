package com.example.data

import com.example.model.Product
import com.example.model.SectorType

object UniversalCatalog {

    val allProducts: List<Product> = listOf(
        // === SECTOR 1: COMIDA / FASTFOOD ===
        Product(
            id = "F001",
            name = "Hamburguesa Cyber-Angus Doble",
            sector = SectorType.FOOD,
            category = "Hamburguesas",
            price = 9.50,
            cost = 4.20,
            stock = 45,
            sku = "FOOD-ANGUS-DBL",
            barcode = "770123456001",
            description = "Doble carne Angus 200g, queso cheddar fundido, tocino crujiente y salsa secreta.",
            aiRecommendationNote = "Excelente maridaje con Papas Rústicas y Milkshake de Nutella."
        ),
        Product(
            id = "F002",
            name = "Pizza Neón Pepperoni Especial",
            sector = SectorType.FOOD,
            category = "Pizzas",
            price = 14.00,
            cost = 6.00,
            stock = 30,
            sku = "FOOD-PIZZA-PEP",
            barcode = "770123456002",
            description = "Masa madre 48h, salsa pomodoro San Marzano, mozzarella fior di latte y pepperoni prémium.",
            aiRecommendationNote = "Sugerir combo familiar con 2 Refrescos Artesanales para subir ticket."
        ),
        Product(
            id = "F003",
            name = "Alitas BBQ Ahumadas x10",
            sector = SectorType.FOOD,
            category = "Entradas",
            price = 11.00,
            cost = 5.10,
            stock = 25,
            sku = "FOOD-ALITAS-BBQ",
            barcode = "770123456003",
            description = "Alitas bañadas en salsa barbacoa ahumada con leña de manzano y apio con aderezo blue cheese.",
            aiRecommendationNote = "Ideal como entrada complementaria para pedidos grupales."
        ),
        Product(
            id = "F004",
            name = "Papas Rústicas Trufa & Cheddar",
            sector = SectorType.FOOD,
            category = "Guarniciones",
            price = 4.50,
            cost = 1.40,
            stock = 60,
            sku = "FOOD-PAPAS-TRU",
            barcode = "770123456004",
            description = "Papas cortadas a mano con aceite de trufa blanca, sal marina y baño de queso cheddar.",
            aiRecommendationNote = "Top 1 en Up-selling automático al seleccionar hamburguesas."
        ),
        Product(
            id = "F005",
            name = "Refresco Artesanal Zero 500ml",
            sector = SectorType.FOOD,
            category = "Bebidas",
            price = 2.50,
            cost = 0.80,
            stock = 80,
            sku = "FOOD-BEB-ZERO",
            barcode = "770123456005",
            description = "Bebida gasificada de extractos botánicos naturales, sin azúcar añadida ni conservantes.",
            aiRecommendationNote = "Venta cruzada natural para cualquier platillo principal."
        ),
        Product(
            id = "F006",
            name = "Milkshake Nutella & Oreo",
            sector = SectorType.FOOD,
            category = "Postres",
            price = 5.00,
            cost = 1.90,
            stock = 20,
            sku = "FOOD-MILK-OREO",
            barcode = "770123456006",
            description = "Helado artesanal de vainilla batido con abundante Nutella y trozos crujientes de galleta Oreo.",
            aiRecommendationNote = "Postre de alto margen para cierre de orden."
        ),

        // === SECTOR 2: BODEGA / MINIMARKET ===
        Product(
            id = "M001",
            name = "Arroz Extra Selección 1kg",
            sector = SectorType.MINIMARKET,
            category = "Abarrotes",
            price = 1.80,
            cost = 1.20,
            stock = 120,
            sku = "MKT-ARROZ-1KG",
            barcode = "770234567001",
            description = "Grano largo seleccionado, libre de impurezas y con alta absorción de agua.",
            aiRecommendationNote = "Vincular con Aceite Vegetal y Huevos para pack de canasta básica."
        ),
        Product(
            id = "M002",
            name = "Aceite Vegetal Puro 1L",
            sector = SectorType.MINIMARKET,
            category = "Abarrotes",
            price = 3.20,
            cost = 2.40,
            stock = 90,
            sku = "MKT-ACEITE-1L",
            barcode = "770234567002",
            description = "Aceite comestible de soya refinado, enriquecido con vitaminas A y D.",
            aiRecommendationNote = "Producto ancla de consumo diario."
        ),
        Product(
            id = "M003",
            name = "Leche Entera UHT 1L",
            sector = SectorType.MINIMARKET,
            category = "Lácteos",
            price = 1.50,
            cost = 1.05,
            stock = 75,
            sku = "MKT-LECHE-1L",
            barcode = "770234567003",
            description = "Leche 100% de vaca homogeneizada y ultrapasteurizada de larga duración.",
            aiRecommendationNote = "Sugerir pack con Café Tostado y Galletas de Avena."
        ),
        Product(
            id = "M004",
            name = "Pack Huevo Fresco x12",
            sector = SectorType.MINIMARKET,
            category = "Frescos",
            price = 3.00,
            cost = 2.10,
            stock = 40,
            sku = "MKT-HUEVO-12P",
            barcode = "770234567004",
            description = "Huevos frescos clasificados grandes de granja certificada.",
            aiRecommendationNote = "Baja rotación si no se exhibe en caja rápida."
        ),
        Product(
            id = "M005",
            name = "Café Tostado Premium 250g",
            sector = SectorType.MINIMARKET,
            category = "Despensa",
            price = 4.50,
            cost = 2.80,
            stock = 35,
            sku = "MKT-CAFE-250G",
            barcode = "770234567005",
            description = "Café arábica de origen de altura con notas achocolatadas y acidez balanceada.",
            aiRecommendationNote = "Gran potencial de recurrencia en clientes matutinos."
        ),
        Product(
            id = "M006",
            name = "Detergente Concentrado 2L",
            sector = SectorType.MINIMARKET,
            category = "Limpieza",
            price = 6.80,
            cost = 4.30,
            stock = 4, // Stock crítico intencional para alerta IA
            sku = "MKT-DET-2L",
            barcode = "770234567006",
            description = "Fórmula biodegradable con enzimas activas remueve manchas difíciles a baja temperatura.",
            aiRecommendationNote = "¡ALERTA STOCK CRÍTICO! Reabastecer inmediatamente."
        ),

        // === SECTOR 3: FERRETERÍA / INDUSTRIAL ===
        Product(
            id = "H001",
            name = "Taladro Percutor 20V Pro",
            sector = SectorType.HARDWARE,
            category = "Herramientas Eléctricas",
            price = 75.00,
            cost = 45.00,
            stock = 15,
            sku = "FER-TALADRO-20V",
            barcode = "770345678001",
            description = "Motor sin escobillas (Brushless), 2 baterías de litio 2.0Ah y cargador rápido inteligente.",
            aiRecommendationNote = "Sugerir set de brocas titanio y guantes kevlar como combo maestro."
        ),
        Product(
            id = "H002",
            name = "Set Destornilladores Titanio x12",
            sector = SectorType.HARDWARE,
            category = "Herramientas Manuales",
            price = 18.50,
            cost = 9.80,
            stock = 28,
            sku = "FER-DESTORN-12P",
            barcode = "770345678002",
            description = "Puntas magnéticas tratadas térmicamente con mango ergonómico antideslizante bimaterial.",
            aiRecommendationNote = "Venta complementaria imprescindible para electricistas y mecánicos."
        ),
        Product(
            id = "H003",
            name = "Cinta Métrica Láser 50m",
            sector = SectorType.HARDWARE,
            category = "Medición",
            price = 32.00,
            cost = 17.50,
            stock = 18,
            sku = "FER-LASER-50M",
            barcode = "770345678003",
            description = "Medición de distancias, áreas y volúmenes con precisión milimétrica y pantalla LCD iluminada.",
            aiRecommendationNote = "Recomendada para arquitectos y contratistas."
        ),
        Product(
            id = "H004",
            name = "Pintura Látex Lavable Balde 5G",
            sector = SectorType.HARDWARE,
            category = "Pinturas",
            price = 48.00,
            cost = 29.00,
            stock = 3, // Stock crítico intencional para alerta IA
            sku = "FER-PINT-5GAL",
            barcode = "770345678004",
            description = "Máximo cubrimiento antimoho para interiores y exteriores, acabado mate aterciopelado.",
            aiRecommendationNote = "¡ALERTA STOCK CRÍTICO! Ofrecer brochas y rodillos para elevar margen."
        ),
        Product(
            id = "H005",
            name = "Pack 100 Tornillos Autoperforantes",
            sector = SectorType.HARDWARE,
            category = "Fijaciones",
            price = 6.00,
            cost = 2.40,
            stock = 150,
            sku = "FER-TORN-100P",
            barcode = "770345678005",
            description = "Acero galvanizado cabeza hexagonal con golilla de goma para techado y perfiles metálicos.",
            aiRecommendationNote = "Artículo de alta frecuencia en caja."
        ),
        Product(
            id = "H006",
            name = "Guantes Seguridad Cuero Kevlar",
            sector = SectorType.HARDWARE,
            category = "Seguridad / EPP",
            price = 8.50,
            cost = 3.90,
            stock = 40,
            sku = "FER-GUANTES-KEV",
            barcode = "770345678006",
            description = "Resistencia superior a cortes nivel 5, palma reforzada y ajuste elástico en muñeca.",
            aiRecommendationNote = "Obligatorio en normativas de seguridad laboral."
        ),

        // === SECTOR 4: CIBERSEGURIDAD CORPORATIVA ===
        Product(
            id = "C001",
            name = "Licencia EDR Threat Hunter Anual",
            sector = SectorType.CYBERSECURITY,
            category = "Endpoint Protection",
            price = 120.00,
            cost = 40.00,
            stock = 999, // Software SaaS
            sku = "CYB-EDR-PRO-1Y",
            barcode = "770456789001",
            description = "Detección de malware zero-day impulsado por IA, aislamiento de host y telemetría MITRE ATT&CK.",
            aiRecommendationNote = "Ofrecer add-on de Monitoreo SOC 24/7 con 15% de descuento."
        ),
        Product(
            id = "C002",
            name = "Auditoría Smart Contracts DeFi",
            sector = SectorType.CYBERSECURITY,
            category = "Web3 & Blockchain",
            price = 850.00,
            cost = 250.00,
            stock = 10,
            sku = "CYB-SMART-AUDIT",
            barcode = "770456789002",
            description = "Análisis estático y dinámico formal en Solidity/Vyper, detección de reentrancy, overflow y oráculo exploits.",
            aiRecommendationNote = "Servicio clave para protocolos cripto y tesorerías descentralizadas."
        ),
        Product(
            id = "C003",
            name = "Firewall Appliance NGFW Cyber-Shield",
            sector = SectorType.CYBERSECURITY,
            category = "Infraestructura",
            price = 450.00,
            cost = 260.00,
            stock = 8,
            sku = "CYB-NGFW-500",
            barcode = "770456789003",
            description = "Dispositivo rackeable 1U con inspección profunda SSL/TLS, VPN WireGuard y prevención de intrusiones (IPS).",
            aiRecommendationNote = "Vincular con contratos de soporte técnico anual."
        ),
        Product(
            id = "C004",
            name = "Servicio Pentesting Red Interna",
            sector = SectorType.CYBERSECURITY,
            category = "Evaluación Ofensiva",
            price = 600.00,
            cost = 180.00,
            stock = 12,
            sku = "CYB-PENTEST-INT",
            barcode = "770456789004",
            description = "Simulación de adversario APT, escalada de privilegios en Active Directory y reporte ejecutivo CVSS v3.",
            aiRecommendationNote = "Requerimiento anual para certificaciones ISO 27001 y PCI-DSS."
        ),
        Product(
            id = "C005",
            name = "Plan Backup Encriptado Cloud 5TB",
            sector = SectorType.CYBERSECURITY,
            category = "Resiliencia & DR",
            price = 80.00,
            cost = 22.00,
            stock = 999,
            sku = "CYB-CLOUD-BK-5T",
            barcode = "770456789005",
            description = "Almacenamiento inmutable WORM contra ataques de ransomware con cifrado local AES-256 antes del envío.",
            aiRecommendationNote = "Garantía de recuperación ante desastres para empresas medianas."
        ),
        Product(
            id = "C006",
            name = "Token Hardware FIDO2 NFC",
            sector = SectorType.CYBERSECURITY,
            category = "Autenticación Zero-Trust",
            price = 45.00,
            cost = 19.00,
            stock = 55,
            sku = "CYB-FIDO2-KEY",
            barcode = "770456789006",
            description = "Llave de seguridad criptográfica física resistente al phishing para acceso a cuentas corporativas y SSH.",
            aiRecommendationNote = "Excelente para implementar autenticación multifactor física en empleados clave."
        )
    )

    fun getProductsBySector(sector: SectorType): List<Product> {
        return allProducts.filter { it.sector == sector }
    }
}
