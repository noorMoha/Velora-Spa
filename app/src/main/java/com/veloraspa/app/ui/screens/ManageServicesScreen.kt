package com.veloraspa.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veloraspa.app.util.SpaNotificationHelper
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veloraspa.app.R
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.ManageServicesUiState
import com.veloraspa.app.ui.viewmodel.ManageServicesViewModel

private val BackgroundPink = Color(0xFFF3E5E6)
private val DarkBrown = Color(0xFF5D3A24)
private val CardCream = Color(0xFFF3EAD8)
private val MutedGold = Color(0xFFA68B67)
private val TextDark = Color(0xFF3E2723)

@Composable
fun ManageServicesRoute(
    viewModel: ManageServicesViewModel,
    onBackClick: () -> Unit,
    onAddServiceClick: () -> Unit,
    onEditServiceClick: (ServiceEntity) -> Unit,
    onNavigateHome: () -> Unit = {},
    onNavigateBookings: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val backgroundPink = Color(0xFFF3E5E6)
    val darkBrown = Color(0xFF5D3A24)
    val cardCream = Color(0xFFF3EAD8)
    val mutedGold = Color(0xFFA68B67)
    val textDark = Color(0xFF3E2723)

    val services = remember {
        mutableStateListOf(
            ManagedServiceItem(1, "Signature Massage", 60, true),
            ManagedServiceItem(2, "HydraFacial Treatment", 45, true),
            ManagedServiceItem(3, "Body Scrub", 60, true),
            ManagedServiceItem(4, "Hair Treatment", 60, true),
            ManagedServiceItem(5, "Deep Tissue Massage", 75, true)
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ManageServicesScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAddServiceClick = onAddServiceClick,
        onToggleServiceActive = viewModel::onToggleServiceActive,
        onDeleteService = viewModel::onDeleteService,
        onEditServiceClick = onEditServiceClick,
        onNavigateHome = onNavigateHome,
        onNavigateBookings = onNavigateBookings,
        onNavigateFavorites = onNavigateFavorites,
        onNavigateProfile = onNavigateProfile,
        modifier = modifier
    )
}

@Composable
fun ManageServicesScreen(
    uiState: ManageServicesUiState,
    onBackClick: () -> Unit,
    onAddServiceClick: () -> Unit,
    onToggleServiceActive: (ServiceEntity, Boolean) -> Unit,
    onDeleteService: (ServiceEntity) -> Unit,
    onEditServiceClick: (ServiceEntity) -> Unit,
    onNavigateHome: () -> Unit = {},
    onNavigateBookings: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = BackgroundPink,
        bottomBar = {
            Column {
                HorizontalDivider(color = Color(0xFFD7C6C7), thickness = 1.dp)
                NavigationBar(
                    containerColor = BackgroundPink,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(64.dp)
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = onNavigateHome,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Home,
                                contentDescription = stringResource(R.string.nav_home),
                                modifier = Modifier.size(30.dp),
                                tint = Color.Black
                            )
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateBookings,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = stringResource(R.string.nav_bookings),
                                modifier = Modifier.size(28.dp),
                                tint = Color(0xFF333333)
                            )
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateFavorites,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.nav_favorites),
                                modifier = Modifier.size(30.dp),
                                tint = Color(0xFF333333)
                            )
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateProfile,
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = stringResource(R.string.nav_profile),
                                modifier = Modifier.size(30.dp),
                                tint = Color(0xFF333333)
                            )
                        },
                        label = null,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.manage_services_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1A1A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddServiceClick,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBrown,
                    contentColor = Color(0xFFEADBC8)
                ),
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.manage_services_add_new),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.manage_services_column_service),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = stringResource(R.string.manage_services_column_actions),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = DarkBrown)
                    }
                }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Switch(
                                    checked = service.isActive,
                                    onCheckedChange = { checked ->
                                        val index = services.indexOfFirst { it.id == service.id }
                                        if (index != -1) {
                                            services[index] = service.copy(isActive = checked)
                                            SpaNotificationHelper.showImportantNotification(
                                                context = context,
                                                title = "Velora Spa • Service Status",
                                                message = "${service.name} is now ${if (checked) "active" else "inactive"}."
                                            )
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = mutedGold,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color(0xFFD5C8B8),
                                        uncheckedBorderColor = Color.Transparent,
                                        checkedBorderColor = Color.Transparent
                                    )
                                )

                                IconButton(
                                    onClick = {
                                        services.remove(service)
                                        SpaNotificationHelper.showImportantNotification(
                                            context = context,
                                            title = "Velora Spa • Service Deleted",
                                            message = "${service.name} has been removed from services."
                                        )
                                    },
                                    modifier = Modifier.size(34.dp)
                uiState.services.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.manage_services_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDark
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.services, key = { it.id }) { service ->
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = CardCream,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = service.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = service.duration,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 13.sp,
                                            color = TextDark
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Switch(
                                            checked = service.isActive,
                                            onCheckedChange = { checked ->
                                                onToggleServiceActive(service, checked)
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = MutedGold,
                                                uncheckedThumbColor = Color.White,
                                                uncheckedTrackColor = Color(0xFFD5C8B8),
                                                uncheckedBorderColor = Color.Transparent,
                                                checkedBorderColor = Color.Transparent
                                            )
                                        )

                                        IconButton(
                                            onClick = { onDeleteService(service) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = stringResource(
                                                    R.string.manage_services_cd_delete,
                                                    service.name
                                                ),
                                                tint = MutedGold,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onEditServiceClick(service) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = stringResource(
                                                    R.string.manage_services_cd_edit,
                                                    service.name
                                                ),
                                                tint = MutedGold,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = cardCream,
            title = {
                Text(
                    text = if (editingService == null) "Add New Service" else "Edit Service",
                    color = textDark,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = serviceNameInput,
                        onValueChange = { serviceNameInput = it },
                        label = { Text("Service Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = serviceDurationInput,
                        onValueChange = { serviceDurationInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Duration (mins)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = serviceNameInput.trim()
                        val mins = serviceDurationInput.toIntOrNull() ?: 60
                        if (trimmedName.isNotEmpty()) {
                            val current = editingService
                            if (current == null) {
                                val nextId = (services.maxOfOrNull { it.id } ?: 0) + 1
                                services.add(ManagedServiceItem(nextId, trimmedName, mins, true))
                                SpaNotificationHelper.showImportantNotification(
                                    context = context,
                                    title = "Velora Spa • Service Added",
                                    message = "$trimmedName ($mins mins) has been added."
                                )
                            } else {
                                val idx = services.indexOfFirst { it.id == current.id }
                                if (idx != -1) {
                                    services[idx] = current.copy(
                                        name = trimmedName,
                                        durationMinutes = mins
                                    )
                                    SpaNotificationHelper.showImportantNotification(
                                        context = context,
                                        title = "Velora Spa • Service Updated",
                                        message = "$trimmedName ($mins mins) has been updated."
                                    )
                                }
                            }
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = darkBrown)
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = textDark)
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ManageServicesScreenPreview() {
    ManageServicesScreen()
private fun ManageServicesScreenPreview() {
    VeloraspaTheme {
        ManageServicesScreen(
            uiState = ManageServicesUiState(
                isLoading = false,
                services = listOf(
                    ServiceEntity(
                        id = "1",
                        name = "Signature Massage",
                        category = "Massage",
                        price = 120.0,
                        duration = "60 mins",
                        description = "Relaxing full-body session",
                        isActive = true
                    ),
                    ServiceEntity(
                        id = "2",
                        name = "HydraFacial Treatment",
                        category = "Facial",
                        price = 95.0,
                        duration = "45 mins",
                        description = "Deep skin hydration",
                        isActive = false
                    )
                )
            ),
            onBackClick = {},
            onAddServiceClick = {},
            onToggleServiceActive = { _, _ -> },
            onDeleteService = {},
            onEditServiceClick = {}
        )
    }
}