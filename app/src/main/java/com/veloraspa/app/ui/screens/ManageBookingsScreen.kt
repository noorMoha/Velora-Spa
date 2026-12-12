package com.veloraspa.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.veloraspa.app.ui.viewmodel.BookingItemUi
import com.veloraspa.app.ui.viewmodel.BookingsAndFavoritesUiState
import com.veloraspa.app.ui.viewmodel.BookingsAndFavoritesViewModel
import com.veloraspa.app.ui.viewmodel.BookingsTab
import com.veloraspa.app.util.SpaNotificationHelper

@Composable
fun ManageBookingsRoute(
    viewModel: BookingsAndFavoritesViewModel,
    onBackClick: () -> Unit = {},
    onRescheduleClick: (BookingItemUi) -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rescheduledOverrides = remember { mutableStateMapOf<Int, Pair<String, String>>() }

    ManageBookingsScreen(
        uiState = uiState,
        rescheduledOverrides = rescheduledOverrides,
        onBackClick = onBackClick,
        onTabSelected = viewModel::onBookingsTabSelected,
        onCancelClick = { booking ->
            viewModel.onCancelBooking(booking.id)
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Booking Cancelled",
                message = "Your ${booking.serviceName ?: "appointment"} (#${booking.id}) has been cancelled."
            )
        },
        onRescheduleClick = onRescheduleClick,
        onConfirmReschedule = { booking, newDate, newTime ->
            rescheduledOverrides[booking.id] = newDate to newTime
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Booking Rescheduled",
                message = "Updated to $newDate at $newTime."
            )
        },
        onMessageShown = viewModel::onMessageShown
    )
}

@Composable
fun ManageBookingsScreen(
    uiState: BookingsAndFavoritesUiState,
    rescheduledOverrides: Map<Int, Pair<String, String>> = emptyMap(),
    onBackClick: () -> Unit = {},
    onTabSelected: (BookingsTab) -> Unit = {},
    onCancelClick: (BookingItemUi) -> Unit = {},
    onRescheduleClick: (BookingItemUi) -> Unit = {},
    onConfirmReschedule: (BookingItemUi, String, String) -> Unit = { _, _, _ -> },
    onMessageShown: () -> Unit = {}
) {
    val resources = LocalContext.current.resources
    val snackbarHostState = remember { SnackbarHostState() }
    var bookingToReschedule by remember { mutableStateOf<BookingItemUi?>(null) }

    LaunchedEffect(uiState.messageRes) {
        val messageRes = uiState.messageRes
        if (messageRes != null) {
            snackbarHostState.showSnackbar(resources.getString(messageRes))
            onMessageShown()
        }
    }

    bookingToReschedule?.let { targetBooking ->
        val currentOverride = rescheduledOverrides[targetBooking.id]
        var dateInput by remember(targetBooking.id) {
            mutableStateOf(currentOverride?.first ?: targetBooking.date)
        }
        var timeInput by remember(targetBooking.id) {
            mutableStateOf(currentOverride?.second ?: targetBooking.time)
        }

        AlertDialog(
            onDismissRequest = { bookingToReschedule = null },
            title = {
                Text(
                    text = "Reschedule Booking",
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedDate = dateInput.trim().ifBlank { targetBooking.date }
                        val updatedTime = timeInput.trim().ifBlank { targetBooking.time }
                        onConfirmReschedule(targetBooking, updatedDate, updatedTime)
                        onRescheduleClick(targetBooking)
                        bookingToReschedule = null
                    }
                ) {
                    Text(
                        text = "Save",
                        color = DarkBrown,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToReschedule = null }) {
                    Text(
                        text = stringResource(R.string.cancel_button),
                        color = SoftBrown
                    )
                }
            }
        )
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
                    text = stringResource(R.string.my_bookings_title),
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpaTabButton(
                    textRes = R.string.bookings_tab_upcoming,
                    isSelected = uiState.selectedBookingsTab == BookingsTab.UPCOMING,
                    onClick = { onTabSelected(BookingsTab.UPCOMING) }
                )
                SpaTabButton(
                    textRes = R.string.bookings_tab_history,
                    isSelected = uiState.selectedBookingsTab == BookingsTab.HISTORY,
                    onClick = { onTabSelected(BookingsTab.HISTORY) }
                )
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DarkBrown)
                    }
                }

                uiState.visibleBookings.isEmpty() -> {
                    SpaEmptyState(messageRes = R.string.bookings_empty)
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.visibleBookings, key = { it.id }) { booking ->
                            val overridePair = rescheduledOverrides[booking.id]
                            val displayBooking = if (overridePair != null) {
                                booking.copy(
                                    date = overridePair.first,
                                    time = overridePair.second
                                )
                            } else {
                                booking
                            }

                            BookingItemCard(
                                booking = displayBooking,
                                isUpcoming = uiState.selectedBookingsTab == BookingsTab.UPCOMING,
                                onCancelClick = { onCancelClick(displayBooking) },
                                onRescheduleClick = { bookingToReschedule = displayBooking }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Pill-shaped tab button shared by My Bookings and My Favorites
@Composable
fun RowScope.SpaTabButton(
    @StringRes textRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(40.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) DarkBrown else CardBackground
        ),
        border = if (!isSelected) BorderStroke(1.dp, DarkBrown.copy(alpha = 0.3f)) else null
    ) {
        Text(
            text = stringResource(textRes),
            color = if (isSelected) Color.White else DarkBrown,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SpaEmptyState(@StringRes messageRes: Int) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(messageRes),
            color = SoftBrown,
            fontSize = 15.sp
        )
    }
}

@Composable
fun BookingItemCard(
    booking: BookingItemUi,
    isUpcoming: Boolean,
    onCancelClick: () -> Unit,
    onRescheduleClick: () -> Unit
) {
    val badgeBgColor = when (booking.status) {
        BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> AccentGreen
        BookingStatus.CANCELLED -> AccentRed
        else -> Color.White.copy(alpha = 0.8f)
    }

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
                    text = booking.serviceName ?: stringResource(R.string.bookings_unknown_service),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DarkBrown
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBgColor
                ) {
                    Text(
                        text = bookingStatusLabel(booking.status),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.bookings_id_format, booking.id),
                fontSize = 12.sp,
                color = SoftBrown
            )

            Spacer(modifier = Modifier.height(10.dp))

            BookingInfoRow(
                icon = Icons.Default.Person,
                contentDescriptionRes = R.string.bookings_cd_specialist,
                text = booking.specialistName ?: stringResource(R.string.bookings_unknown_specialist)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BookingInfoRow(
                    icon = Icons.Default.CalendarToday,
                    contentDescriptionRes = R.string.bookings_cd_date,
                    text = booking.date
                )
                BookingInfoRow(
                    icon = Icons.Default.Schedule,
                    contentDescriptionRes = R.string.bookings_cd_time,
                    text = booking.time
                )
            }

            if (isUpcoming) {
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
                        onClick = onRescheduleClick,
                        modifier = Modifier.height(34.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkBrown),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.bookings_reschedule),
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

@Composable
fun BookingInfoRow(
    icon: ImageVector,
    @StringRes contentDescriptionRes: Int,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(contentDescriptionRes),
            tint = SoftBrown,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = DarkBrown
        )
    }
}

@Composable
fun bookingStatusLabel(status: String): String = when (status) {
    BookingStatus.CONFIRMED -> stringResource(R.string.bookings_status_confirmed)
    BookingStatus.COMPLETED -> stringResource(R.string.bookings_status_completed)
    BookingStatus.CANCELLED -> stringResource(R.string.bookings_status_cancelled)
    else -> stringResource(R.string.bookings_status_pending)
}

@Preview(showBackground = true)
@Composable
fun ManageBookingsScreenPreview() {
    ManageBookingsScreen(
        uiState = BookingsAndFavoritesUiState(
            isLoading = false,
            upcomingBookings = listOf(
                BookingItemUi(1, "Signature Massage", "Evelyn Vance", "2026-12-15", "10:00 AM", BookingStatus.CONFIRMED),
                BookingItemUi(2, "Rose Facial", "Sophia Chen", "2026-12-18", "02:00 PM", BookingStatus.CONFIRMED)
            )
        )
    )
}
