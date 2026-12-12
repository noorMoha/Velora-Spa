package com.veloraspa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veloraspa.app.R
import com.veloraspa.app.data.local.BookingStatus
import com.veloraspa.app.ui.theme.AccentGreen
import com.veloraspa.app.ui.theme.AccentRed
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.viewmodel.AllAppointmentsUiState
import com.veloraspa.app.ui.viewmodel.AllAppointmentsViewModel
import com.veloraspa.app.ui.viewmodel.AppointmentFilter
import com.veloraspa.app.ui.viewmodel.BookingItemUi

@Composable
fun AllAppointmentsRoute(
    viewModel: AllAppointmentsViewModel,
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AllAppointmentsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFilterSelected = viewModel::onFilterSelected,
        onConfirmClick = { viewModel.onConfirm(it.id) },
        onCompleteClick = { viewModel.onComplete(it.id) },
        onCancelClick = { viewModel.onCancel(it.id) },
        onMessageShown = viewModel::onMessageShown
    )
}

@Composable
fun AllAppointmentsScreen(
    uiState: AllAppointmentsUiState,
    onBackClick: () -> Unit = {},
    onFilterSelected: (AppointmentFilter) -> Unit = {},
    onConfirmClick: (BookingItemUi) -> Unit = {},
    onCompleteClick: (BookingItemUi) -> Unit = {},
    onCancelClick: (BookingItemUi) -> Unit = {},
    onMessageShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val feedbackMessage = uiState.messageRes?.let { stringResource(it) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PinkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onBackClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = DarkBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.all_appointments_title),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Medium,
                    color = SoftBrown,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        },
        containerColor = PinkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppointmentFilter.entries.forEach { filter ->
                    val isSelected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterSelected(filter) },
                        label = {
                            Text(
                                text = stringResource(filter.labelRes),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White else DarkBrown
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkBrown,
                            containerColor = CardBackground
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = DarkBrown.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DarkBrown)
                    }
                }

                uiState.visibleAppointments.isEmpty() -> {
                    SpaEmptyState(messageRes = R.string.appointments_empty)
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.visibleAppointments, key = { it.id }) { appointment ->
                            AdminAppointmentCard(
                                appointment = appointment,
                                onConfirmClick = { onConfirmClick(appointment) },
                                onCompleteClick = { onCompleteClick(appointment) },
                                onCancelClick = { onCancelClick(appointment) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAppointmentCard(
    appointment: BookingItemUi,
    onConfirmClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val badgeBgColor = when (appointment.status) {
        BookingStatus.CONFIRMED -> AccentGreen
        BookingStatus.CANCELLED -> AccentRed
        BookingStatus.COMPLETED -> DarkBrown.copy(alpha = 0.15f)
        else -> Color.White.copy(alpha = 0.85f)
    }
    val serviceName = appointment.serviceName ?: stringResource(R.string.bookings_unknown_service)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.appointments_title_format, appointment.id, serviceName),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkBrown,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBgColor
                ) {
                    Text(
                        text = bookingStatusLabel(appointment.status),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            BookingInfoRow(
                icon = Icons.Default.Person,
                contentDescriptionRes = R.string.bookings_cd_specialist,
                text = stringResource(
                    R.string.appointments_specialist_format,
                    appointment.specialistName ?: stringResource(R.string.bookings_unknown_specialist)
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BookingInfoRow(
                    icon = Icons.Default.CalendarToday,
                    contentDescriptionRes = R.string.bookings_cd_date,
                    text = appointment.date
                )
                BookingInfoRow(
                    icon = Icons.Default.Schedule,
                    contentDescriptionRes = R.string.bookings_cd_time,
                    text = appointment.time
                )
            }

            val isPending = appointment.status == BookingStatus.PENDING
            if (isPending || appointment.status == BookingStatus.CONFIRMED) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, DarkBrown.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cancel_button),
                            color = DarkBrown,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = if (isPending) onConfirmClick else onCompleteClick,
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkBrown),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isPending) R.string.appointments_confirm else R.string.appointments_complete
                            ),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AllAppointmentsScreenPreview() {
    AllAppointmentsScreen(
        uiState = AllAppointmentsUiState(
            isLoading = false,
            appointments = listOf(
                BookingItemUi(1, "Signature Massage", "Evelyn Vance", "2026-12-15", "10:00 AM", BookingStatus.CONFIRMED),
                BookingItemUi(2, "Rose Facial", "Sophia Chen", "2026-12-18", "02:00 PM", BookingStatus.PENDING)
            )
        )
    )
}
