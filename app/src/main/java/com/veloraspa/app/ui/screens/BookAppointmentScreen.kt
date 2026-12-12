package com.veloraspa.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.veloraspa.app.R
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.StarYellow
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.BookAppointmentUiState
import com.veloraspa.app.ui.viewmodel.BookAppointmentViewModel
import com.veloraspa.app.util.SpaNotificationHelper
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

private val CalendarAccentSurface = Color(0xFFF3B8BE)
private val UnselectedSlotSurface = Color(0xFFF3D4D8)
private val SpecialistCardSurface = Color(0xFFC5A379)

private data class CalendarMonthState(
    val year: Int,
    val month: Int // 0..11 (Calendar.JANUARY .. Calendar.DECEMBER)
) {
    fun previousMonth(): CalendarMonthState {
        return if (month == Calendar.JANUARY) {
            CalendarMonthState(year = year - 1, month = Calendar.DECEMBER)
        } else {
            CalendarMonthState(year = year, month = month - 1)
        }
    }

    fun nextMonth(): CalendarMonthState {
        return if (month == Calendar.DECEMBER) {
            CalendarMonthState(year = year + 1, month = Calendar.JANUARY)
        } else {
            CalendarMonthState(year = year, month = month + 1)
        }
    }

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance(Locale.ENGLISH).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun leadingBlanksSunFirst(): Int {
        val cal = Calendar.getInstance(Locale.ENGLISH).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 0
        }
    }

    fun fullMonthUpperEnglish(): String {
        val symbols = DateFormatSymbols(Locale.ENGLISH)
        return symbols.months.getOrElse(month) { "" }.uppercase(Locale.ENGLISH)
    }

    fun shortMonthEnglish(): String {
        val symbols = DateFormatSymbols(Locale.ENGLISH)
        return symbols.shortMonths.getOrElse(month) { "" }
    }
}

@Composable
fun BookAppointmentRoute(
    onBackClick: () -> Unit,
    onBookingConfirmed: (date: String, time: String, specialist: String) -> Unit,
    viewModel: BookAppointmentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.bookingConfirmed) {
        if (uiState.bookingConfirmed) {
            val message = context.resources.getString(
                R.string.book_appointment_success_toast,
                uiState.confirmedDate,
                uiState.confirmedTime
            )
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()
            val date = uiState.confirmedDate
            val time = uiState.confirmedTime
            val specialist = uiState.specialistName
            viewModel.consumeBookingConfirmedEvent()
            onBookingConfirmed(date, time, specialist)
        }
    }

    LaunchedEffect(uiState.errorMessageResId) {
        uiState.errorMessageResId?.let { resId ->
            Toast.makeText(context, context.resources.getString(resId), Toast.LENGTH_SHORT).show()
        }
    }

    BookAppointmentScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onDaySelected = viewModel::onDaySelected,
        onTimeSelected = viewModel::onTimeSelected,
        onConfirmBookingClick = { formattedDate ->
            viewModel.confirmBooking(formattedDate)
        },
        onBookingConfirmed = onBookingConfirmed
    )
}

@Composable
fun BookAppointmentScreen(
    uiState: BookAppointmentUiState = BookAppointmentUiState(),
    onBackClick: () -> Unit = {},
    onDaySelected: (Int) -> Unit = {},
    onTimeSelected: (String) -> Unit = {},
    onConfirmBookingClick: (formattedDate: String) -> Unit = {},
    onBookingConfirmed: (date: String, time: String, specialist: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val initialMonthState = remember {
        val now = Calendar.getInstance(Locale.ENGLISH)
        CalendarMonthState(
            year = now.get(Calendar.YEAR),
            month = now.get(Calendar.MONTH)
        )
    }
    var currentMonthState by remember { mutableStateOf(initialMonthState) }

    val maxDayInMonth = currentMonthState.daysInMonth()
    val safeSelectedDay = uiState.selectedDay.coerceIn(1, maxDayInMonth)
    LaunchedEffect(currentMonthState, maxDayInMonth, uiState.selectedDay) {
        if (uiState.selectedDay != safeSelectedDay) {
            onDaySelected(safeSelectedDay)
        }
    }

    val leadingBlanks = currentMonthState.leadingBlanksSunFirst()
    val daysInMonth = (1..maxDayInMonth).toList()

    val monthTitle = currentMonthState.fullMonthUpperEnglish()
    val yearTitle = currentMonthState.year.toString()

    val timeSlots = listOf(
        stringResource(R.string.slot_10_00_am),
        stringResource(R.string.slot_12_30_pm),
        stringResource(R.string.slot_12_00_am),
        stringResource(R.string.slot_12_20_pm),
        stringResource(R.string.slot_2_00_pm),
        stringResource(R.string.slot_5_00_pm)
    )

    val formattedSelectedDate = "${currentMonthState.shortMonthEnglish()} $safeSelectedDay, ${currentMonthState.year}"

    Scaffold(
        modifier = modifier.fillMaxSize(),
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
                        .minimumInteractiveComponentSize()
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
                        contentDescription = stringResource(R.string.book_appointment_cd_back),
                        tint = DarkBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.book_appointment_title),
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppointmentCalendarCard(
                yearText = yearTitle,
                monthText = monthTitle,
                leadingBlanks = leadingBlanks,
                days = daysInMonth,
                selectedDay = safeSelectedDay,
                onSelectDay = onDaySelected,
                onPreviousMonth = { currentMonthState = currentMonthState.previousMonth() },
                onNextMonth = { currentMonthState = currentMonthState.nextMonth() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = stringResource(R.string.book_appointment_time_label),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                timeSlots.chunked(3).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            val isSelected = slot == uiState.selectedTime
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isSelected) DarkBrown else UnselectedSlotSurface)
                                    .clickable { onTimeSelected(slot) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = slot,
                                    color = if (isSelected) Color.White else DarkBrown,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BookingSpecialistCard(
                name = uiState.specialistName,
                role = uiState.specialistRole,
                rating = uiState.specialistRating
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    SpaNotificationHelper.showImportantNotification(
                        context = context,
                        title = "Velora Spa • Booking Confirmed",
                        message = "Appointment with ${uiState.specialistName} on $formattedSelectedDate at ${uiState.selectedTime}."
                    )
                    onConfirmBookingClick(formattedSelectedDate)
                    onBookingConfirmed(formattedSelectedDate, uiState.selectedTime, uiState.specialistName)
                },
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBrown)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.book_appointment_confirm_button),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AppointmentCalendarCard(
    yearText: String,
    monthText: String,
    leadingBlanks: Int,
    days: List<Int>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val weekDays = listOf(
        stringResource(R.string.day_sun),
        stringResource(R.string.day_mon),
        stringResource(R.string.day_tue),
        stringResource(R.string.day_wed),
        stringResource(R.string.day_thu),
        stringResource(R.string.day_fri),
        stringResource(R.string.day_sat)
    )
    val totalCells = leadingBlanks + days.size
    val remainder = totalCells % 7
    val trailingBlanks = if (remainder == 0) 0 else 7 - remainder

    val calendarCells: List<Int?> = buildList {
        repeat(leadingBlanks) { add(null) }
        addAll(days)
        repeat(trailingBlanks) { add(null) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.5.dp, DarkBrown),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = CalendarAccentSurface
                ) {
                    Text(
                        text = yearText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = DarkBrown,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = monthText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = DarkBrown,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CalendarAccentSurface)
                    .padding(vertical = 4.dp)
            ) {
                weekDays.forEach { dayTitle ->
                    Text(
                        text = dayTitle,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                calendarCells.chunked(7).forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        weekRow.forEach { day ->
                            if (day == null) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(0.5.dp, SoftBrown.copy(alpha = 0.35f))
                                )
                            } else {
                                val isSelected = day == selectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.5.dp,
                                            color = if (isSelected) DarkBrown else SoftBrown.copy(alpha = 0.35f)
                                        )
                                        .background(
                                            if (isSelected) CalendarAccentSurface.copy(alpha = 0.5f)
                                            else Color.Transparent
                                        )
                                        .clickable { onSelectDay(day) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = DarkBrown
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

@Composable
private fun BookingSpecialistCard(
    name: String,
    role: String,
    rating: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SpecialistCardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(CardBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.book_appointment_cd_specialist_avatar),
                    tint = DarkBrown,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkBrown
                )
                Text(
                    text = role,
                    fontSize = 13.sp,
                    color = SoftBrown
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.book_appointment_cd_rating),
                        tint = StarYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = rating,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookAppointmentScreenPreview() {
    VeloraspaTheme {
        BookAppointmentScreen(
            uiState = BookAppointmentUiState(),
            onBackClick = {},
            onDaySelected = {},
            onTimeSelected = {},
            onConfirmBookingClick = {}
        )
    }
}