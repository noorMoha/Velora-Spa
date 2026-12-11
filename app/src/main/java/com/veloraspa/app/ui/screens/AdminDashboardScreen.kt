package com.veloraspa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.veloraspa.app.R
import com.veloraspa.app.data.local.PopularServiceStat
import com.veloraspa.app.data.local.VeloraDatabase
import com.veloraspa.app.data.repository.DashboardRepository
import com.veloraspa.app.data.repository.DashboardStats
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminDashboardRoute(
    onNavigateToManageServices: () -> Unit = {},
    onNavigateToAllAppointments: () -> Unit = {},
    onNavigateToSpecialists: () -> Unit = {},
    onNavigateToConsumer: () -> Unit = {},
    onNavigateToStaffProfile: () -> Unit = {},
    viewModel: AdminViewModel? = null
) {
    val resolvedViewModel: AdminViewModel = viewModel ?: run {
        val context = LocalContext.current
        val database = remember { VeloraDatabase.getDatabase(context) }
        val repository = remember {
            DashboardRepository(
                bookingDao = database.bookingDao(),
                specialistDao = database.specialistDao()
            )
        }
        viewModel(factory = AdminViewModel.Factory(repository))
    }

    val stats by resolvedViewModel.dashboardStats.collectAsState()

    AdminDashboardScreen(
        stats = stats,
        onNavigateToManageServices = onNavigateToManageServices,
        onNavigateToAllAppointments = onNavigateToAllAppointments,
        onNavigateToSpecialists = onNavigateToSpecialists,
        onNavigateToConsumer = onNavigateToConsumer,
        onNavigateToStaffProfile = onNavigateToStaffProfile
    )
}

@Composable
fun AdminDashboardScreen(
    stats: DashboardStats = DashboardStats(),
    onNavigateToManageServices: () -> Unit = {},
    onNavigateToAllAppointments: () -> Unit = {},
    onNavigateToSpecialists: () -> Unit = {},
    onNavigateToConsumer: () -> Unit = {},
    onNavigateToStaffProfile: () -> Unit = {}
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            VeloraCustomerBottomNav(
                selectedTab = 0,
                onHomeClick = {},
                onBookingsClick = onNavigateToAllAppointments,
                onFavoritesClick = onNavigateToManageServices,
                onProfileClick = onNavigateToStaffProfile
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(id = R.string.admin_welcome_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(id = R.string.admin_welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = stringResource(id = R.string.metric_appointments_today),
                        count = stats.todayBookingsCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = stringResource(id = R.string.metric_pending_bookings),
                        count = stats.pendingBookingsCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = stringResource(id = R.string.metric_active_specialists),
                        count = stats.activeSpecialistsCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = stringResource(id = R.string.admin_shortcuts_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AdminShortcutBox(
                            label = stringResource(id = R.string.shortcut_manage_services),
                            icon = Icons.Outlined.Spa,
                            onClick = onNavigateToManageServices,
                            modifier = Modifier.weight(1f)
                        )
                        AdminShortcutBox(
                            label = stringResource(id = R.string.shortcut_all_bookings),
                            icon = Icons.Outlined.EventNote,
                            onClick = onNavigateToAllAppointments,
                            modifier = Modifier.weight(1f)
                        )
                        AdminShortcutBox(
                            label = stringResource(id = R.string.shortcut_specialists),
                            icon = Icons.Outlined.Badge,
                            onClick = onNavigateToSpecialists,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AdminShortcutBox(
                            label = stringResource(id = R.string.shortcut_consumer),
                            icon = Icons.Outlined.Groups,
                            onClick = onNavigateToConsumer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                Text(
                    text = stringResource(id = R.string.popular_services_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (stats.popularServices.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.popular_services_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(
                    items = stats.popularServices,
                    key = { it.serviceId }
                ) { serviceStat ->
                    PopularServiceRowCard(stat = serviceStat)
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    count: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(115.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AdminShortcutBox(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PopularServiceRowCard(
    stat: PopularServiceStat,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stat.serviceName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stat.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(
                    id = R.string.popular_service_bookings_count,
                    stat.bookingCount
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Admin Dashboard Preview")
@Composable
fun AdminDashboardScreenPreview() {
    VeloraspaTheme {
        AdminDashboardScreen(
            stats = DashboardStats(
                todayBookingsCount = 24,
                pendingBookingsCount = 3,
                activeSpecialistsCount = 8,
                popularServices = listOf(
                    PopularServiceStat(
                        serviceId = "1",
                        serviceName = "Deep Tissue Massage",
                        category = "Massage",
                        price = 250.0,
                        bookingCount = 14
                    )
                )
            )
        )
    }
}