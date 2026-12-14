package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CintropeRepository
import com.example.ui.components.CyberTopBar
import com.example.ui.screens.*
import com.example.ui.theme.*

enum class AppScreen(val label: String, val icon: ImageVector) {
    POS("POS", Icons.Default.ShoppingCart),
    SHIFT("Turno", Icons.Default.PointOfSale),
    LOGISTICS("GPS", Icons.Default.DirectionsBike),
    AI_CORE("IA Core", Icons.Default.AutoAwesome),
    REPORTS("Cierre", Icons.Default.Assessment),
    NOTIFICATIONS("Alertas", Icons.Default.Notifications),
    LEGAL("Legal", Icons.Default.Gavel),
    AUTH_ROLES("Sector/Rol", Icons.Default.AdminPanelSettings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CintropeAppRoot()
            }
        }
    }
}

@Composable
fun CintropeAppRoot() {
    var currentScreen by remember { mutableStateOf(AppScreen.POS) }
    var screenHistory by remember { mutableStateOf(listOf(AppScreen.POS)) }

    val activeSector by CintropeRepository.currentSector.collectAsState()
    val activeRole by CintropeRepository.currentRole.collectAsState()
    val activeShift by CintropeRepository.activeShift.collectAsState()

    fun navigateTo(screen: AppScreen) {
        if (currentScreen != screen) {
            screenHistory = screenHistory + screen
            currentScreen = screen
        }
    }

    fun navigateBack() {
        if (screenHistory.size > 1) {
            val updated = screenHistory.dropLast(1)
            screenHistory = updated
            currentScreen = updated.last()
        } else {
            currentScreen = AppScreen.POS
        }
    }

    // BackHandler support
    BackHandler(enabled = currentScreen != AppScreen.POS) {
        navigateBack()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground),
        topBar = {
            CyberTopBar(
                activeSector = activeSector,
                activeRole = activeRole,
                activeShift = activeShift,
                onOpenSectorSelector = { navigateTo(AppScreen.AUTH_ROLES) },
                onOpenRoleSelector = { navigateTo(AppScreen.AUTH_ROLES) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberSurface,
                contentColor = NeonGreenPrimary,
                tonalElevation = 8.dp
            ) {
                val primaryNavItems = listOf(
                    AppScreen.POS,
                    AppScreen.SHIFT,
                    AppScreen.LOGISTICS,
                    AppScreen.AI_CORE,
                    AppScreen.REPORTS,
                    AppScreen.NOTIFICATIONS,
                    AppScreen.LEGAL
                )

                primaryNavItems.forEach { screen ->
                    val isSelected = currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { navigateTo(screen) },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = screen.label,
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberBlack,
                            selectedTextColor = NeonGreenPrimary,
                            indicatorColor = NeonGreenPrimary,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AppScreen.POS -> PosUniversalScreen(
                    onNavigateToAiUpsell = { navigateTo(AppScreen.AI_CORE) }
                )
                AppScreen.SHIFT -> ShiftManagementScreen(
                    onNavigateToPos = { navigateTo(AppScreen.POS) },
                    onNavigateToCashClose = { navigateTo(AppScreen.REPORTS) }
                )
                AppScreen.LOGISTICS -> LogisticsGpsScreen()
                AppScreen.AI_CORE -> AiCoreScreen(
                    onNavigateToPos = { navigateTo(AppScreen.POS) }
                )
                AppScreen.REPORTS -> CashCloseReportsScreen(
                    onNavigateToShiftOpen = { navigateTo(AppScreen.SHIFT) }
                )
                AppScreen.NOTIFICATIONS -> NotificationsScreen()
                AppScreen.LEGAL -> LegalComplianceScreen()
                AppScreen.AUTH_ROLES -> AuthRoleSectorScreen(
                    onContinueToPos = { navigateTo(AppScreen.POS) }
                )
            }
        }
    }
}
