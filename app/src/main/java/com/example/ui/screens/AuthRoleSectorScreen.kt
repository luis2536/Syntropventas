package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.model.SectorType
import com.example.model.UserRole
import com.example.ui.theme.*

@Composable
fun AuthRoleSectorScreen(
    onContinueToPos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSector by CintropeRepository.currentSector.collectAsState()
    val currentRole by CintropeRepository.currentRole.collectAsState()
    val activeShift by CintropeRepository.activeShift.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header Card
            Surface(
                color = CyberSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(NeonGreenPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = NeonGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "MÓDULO 1: AUTENTICACIÓN & ROLES",
                                color = NeonGreenPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Cintrope Multi-Tenant Core",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Configura la arquitectura de tenant activo y el nivel de privilegios del usuario para adaptar el catálogo, reportes y flujos del sistema en tiempo real.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        InfoBadge(label = "TENANT ID", value = "CORP-MX-092")
                        InfoBadge(label = "CIFRADO", value = "AES-256 GCM")
                        InfoBadge(label = "API CORE", value = "v3.8-Flash")
                    }
                }
            }
        }

        // Section 1: Selector de Sector Comercial
        item {
            Text(
                text = "1. SELECCIONA EL SECTOR COMERCIAL DEL NEGOCIO",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(SectorType.values().size) { index ->
            val sector = SectorType.values()[index]
            val isSelected = sector == currentSector
            val icon = when (sector) {
                SectorType.FOOD -> Icons.Default.Fastfood
                SectorType.MINIMARKET -> Icons.Default.Storefront
                SectorType.HARDWARE -> Icons.Default.Build
                SectorType.CYBERSECURITY -> Icons.Default.Security
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { CintropeRepository.setSector(sector) },
                color = if (isSelected) CyberSurfaceVariant else CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) NeonGreenPrimary else CyberCardBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                if (isSelected) NeonGreenPrimary.copy(alpha = 0.2f) else CyberCardBorder,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) NeonGreenPrimary else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = sector.displayName,
                                color = if (isSelected) NeonGreenPrimary else TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ACTIVO",
                                    color = NeonGreenPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .background(NeonGreenDark, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = sector.subtitle,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = { CintropeRepository.setSector(sector) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = NeonGreenPrimary,
                            unselectedColor = TextMuted
                        )
                    )
                }
            }
        }

        // Section 2: Selector de Roles
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "2. ASIGNACIÓN DE ROL DE USUARIO & PERMISOS",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(UserRole.values().size) { index ->
            val role = UserRole.values()[index]
            val isSelected = role == currentRole
            val roleColor = Color(role.badgeColorHex)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { CintropeRepository.setRole(role) },
                color = if (isSelected) CyberSurfaceVariant else CyberSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) roleColor else CyberCardBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(roleColor, RoundedCornerShape(5.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = role.displayName,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = role.permissionsDesc,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    RadioButton(
                        selected = isSelected,
                        onClick = { CintropeRepository.setRole(role) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = roleColor,
                            unselectedColor = TextMuted
                        )
                    )
                }
            }
        }

        // Continue Button
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onContinueToPos,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreenPrimary,
                    contentColor = CyberBlack
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CONFIRMAR SESIÓN & ENTRAR AL POS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoBadge(label: String, value: String) {
    Column {
        Text(text = label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
    }
}
