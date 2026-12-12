package com.veloraspa.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veloraspa.app.R
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.ManageServicesUiState
import com.veloraspa.app.ui.viewmodel.ManageServicesViewModel
import com.veloraspa.app.util.SpaNotificationHelper

private val MutedGold = Color(0xFFA68B67)
private val TextDark = Color(0xFF3E2723)

private val defaultSpecialistsList = listOf(
    "Evelyn Vance",
    "Sophia Chen",
    "Elena Rostova"
)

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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val assignedSpecialists = remember { mutableStateMapOf<String, String>() }

    ManageServicesScreen(
        uiState = uiState,
        assignedSpecialists = assignedSpecialists,
        onBackClick = onBackClick,
        onAddServiceClick = onAddServiceClick,
        onToggleServiceActive = { service, checked ->
            viewModel.onToggleServiceActive(service, checked)
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Service Status",
                message = "${service.name} is now ${if (checked) "active" else "inactive"}."
            )
        },
        onDeleteService = { service ->
            viewModel.onDeleteService(service)
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Service Deleted",
                message = "${service.name} has been removed from services."
            )
        },
        onEditServiceClick = onEditServiceClick,
        onAssignSpecialist = { service, specialistName ->
            assignedSpecialists[service.id] = specialistName
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Specialist Assigned",
                message = "$specialistName assigned to ${service.name}."
            )
        },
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
    assignedSpecialists: Map<String, String> = emptyMap(),
    availableSpecialists: List<String> = defaultSpecialistsList,
    onAssignSpecialist: (ServiceEntity, String) -> Unit = { _, _ -> },
    onNavigateHome: () -> Unit = {},
    onNavigateBookings: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = PinkBackground,
        bottomBar = {
            Column {
                HorizontalDivider(color = Color(0xFFD7C6C7), thickness = 1.dp)
                NavigationBar(
                    containerColor = PinkBackground,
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = DarkBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.manage_services_title),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Medium,
                    color = SoftBrown,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddServiceClick,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBrown,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.manage_services_add_new),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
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
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = stringResource(R.string.manage_services_column_actions),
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

                uiState.services.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.manage_services_empty),
                            fontSize = 14.sp,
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
                            var specialistMenuExpanded by remember { mutableStateOf(false) }
                            val currentSpecialist = assignedSpecialists[service.id] ?: "Assign Specialist"

                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = CardBackground,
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
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = service.duration,
                                            fontSize = 13.sp,
                                            color = TextDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    specialistMenuExpanded = true
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.PersonAddAlt,
                                                    contentDescription = "Assign Specialist",
                                                    tint = MutedGold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = currentSpecialist,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SoftBrown
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = specialistMenuExpanded,
                                                onDismissRequest = { specialistMenuExpanded = false }
                                            ) {
                                                availableSpecialists.forEach { specialist ->
                                                    DropdownMenuItem(
                                                        text = { Text(specialist) },
                                                        onClick = {
                                                            specialistMenuExpanded = false
                                                            onAssignSpecialist(service, specialist)
                                                        }
                                                    )
                                                }
                                            }
                                        }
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
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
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