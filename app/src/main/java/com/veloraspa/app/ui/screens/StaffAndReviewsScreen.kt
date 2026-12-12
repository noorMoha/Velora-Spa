package com.veloraspa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.veloraspa.app.R
import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.ui.viewmodel.SpecialistViewModel
import com.veloraspa.app.ui.viewmodel.SpecialistsUiState
import com.veloraspa.app.util.SpaNotificationHelper

private val PinkBackground = Color(0xFFF9E6EA)
private val CardCream = Color(0xFFF2ECD7)
private val ButtonCream = Color(0xFFFAF6E8)
private val DarkBrownBorder = Color(0xFF5D4037)
private val ActiveGreenBg = Color(0xFFC8E6C9)
private val ActiveGreenBorder = Color(0xFF66BB6A)
private val AwayPinkBg = Color(0xFFF49FB0)
private val AwayPinkBorder = Color(0xFFC25E70)
private val RatingPillBg = Color(0xFFF5DDE3)
private val StarGold = Color(0xFFE6B84C)

@Composable
fun StaffAndReviewsRoute(
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: SpecialistViewModel = viewModel(
        factory = SpecialistViewModel.provideFactory(context)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StaffAndReviewsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAddSpecialist = { name, specialty, schedule, isActive ->
            viewModel.onAddSpecialist(name, specialty, schedule, isActive)
        },
        onEditSpecialist = { specialist, name, specialty, schedule, isActive ->
            viewModel.onEditSpecialist(specialist, name, specialty, schedule, isActive)
        },
        onUpdateSchedule = { specialist, newSchedule ->
            viewModel.onUpdateSchedule(specialist, newSchedule)
        },
        onMessageShown = { viewModel.onMessageShown() }
    )
}

@Composable
fun StaffAndReviewsScreen(
    uiState: SpecialistsUiState,
    onBackClick: () -> Unit = {},
    onAddSpecialist: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onEditSpecialist: (Specialist, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onUpdateSchedule: (Specialist, String) -> Unit = { _, _ -> },
    onMessageShown: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSpecialist by remember { mutableStateOf<Specialist?>(null) }
    var schedulingSpecialist by remember { mutableStateOf<Specialist?>(null) }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Saved Successfully",
                message = message
            )
            onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = PinkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = DarkBrownBorder,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.admin_specialists_title),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF8D6E63),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ButtonCream,
                    contentColor = Color.Black
                ),
                border = BorderStroke(2.dp, DarkBrownBorder)
            ) {
                Text(
                    text = stringResource(R.string.add_new_specialist_btn),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DarkBrownBorder)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(uiState.specialists, key = { it.id }) { specialist ->
                        SpecialistAdminCard(
                            specialist = specialist,
                            onEditClick = { editingSpecialist = specialist },
                            onManageScheduleClick = { schedulingSpecialist = specialist }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        SpecialistFormDialog(
            title = stringResource(R.string.dialog_add_specialist),
            initialSpecialist = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, specialty, schedule, isActive ->
                onAddSpecialist(name, specialty, schedule, isActive)
                showAddDialog = false
            }
        )
    }

    editingSpecialist?.let { current ->
        SpecialistFormDialog(
            title = stringResource(R.string.dialog_edit_specialist),
            initialSpecialist = current,
            onDismiss = { editingSpecialist = null },
            onSave = { name, specialty, schedule, isActive ->
                onEditSpecialist(current, name, specialty, schedule, isActive)
                editingSpecialist = null
            }
        )
    }

    schedulingSpecialist?.let { current ->
        ManageScheduleDialog(
            specialist = current,
            onDismiss = { schedulingSpecialist = null },
            onSave = { newSchedule ->
                onUpdateSchedule(current, newSchedule)
                schedulingSpecialist = null
            }
        )
    }
}

@Composable
fun SpecialistAdminCard(
    specialist: Specialist,
    onEditClick: () -> Unit,
    onManageScheduleClick: () -> Unit
) {
    val imageRes = getSpecialistDrawable(specialist.name)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardCream),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD7CCC8))
                        .border(2.dp, DarkBrownBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageRes != null) {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = specialist.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = specialist.name,
                            modifier = Modifier.size(44.dp),
                            tint = DarkBrownBorder
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = specialist.name,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    Text(
                        text = specialist.specialty,
                        fontSize = 13.sp,
                        color = Color(0xFF333333)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(RatingPillBg)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(R.string.cd_specialist_rating),
                            tint = StarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = specialist.rating.toString(),
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val scheduleLabel = stringResource(R.string.schedule_prefix)
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(scheduleLabel)
                        }
                        append(specialist.schedule)
                    },
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                val statusBg = if (specialist.isActive) ActiveGreenBg else AwayPinkBg
                val statusBorder = if (specialist.isActive) ActiveGreenBorder else AwayPinkBorder
                val statusText = if (specialist.isActive) {
                    stringResource(R.string.status_active)
                } else {
                    stringResource(R.string.status_away)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusBg)
                        .border(1.dp, statusBorder, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ButtonCream,
                        contentColor = Color.Black
                    ),
                    border = BorderStroke(1.5.dp, Color.Black)
                ) {
                    Text(
                        text = stringResource(R.string.edit_button),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedButton(
                    onClick = onManageScheduleClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ButtonCream,
                        contentColor = Color.Black
                    ),
                    border = BorderStroke(1.5.dp, Color.Black)
                ) {
                    Text(
                        text = stringResource(R.string.manage_schedule_button),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun SpecialistFormDialog(
    title: String,
    initialSpecialist: Specialist?,
    onDismiss: () -> Unit,
    onSave: (name: String, specialty: String, schedule: String, isActive: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initialSpecialist?.name ?: "") }
    var specialty by remember { mutableStateOf(initialSpecialist?.specialty ?: "") }
    var schedule by remember {
        mutableStateOf(initialSpecialist?.schedule ?: "Sun - Thu, 9:00 AM - 5:00 PM")
    }
    var isActive by remember { mutableStateOf(initialSpecialist?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ButtonCream,
        title = { Text(text = title, fontWeight = FontWeight.Bold, color = Color.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it },
                    label = { Text(stringResource(R.string.label_role_specialty)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { schedule = it },
                    label = { Text(stringResource(R.string.label_schedule)) },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isActive) {
                            stringResource(R.string.status_label_active)
                        } else {
                            stringResource(R.string.status_label_away)
                        },
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), specialty.trim(), schedule.trim(), isActive)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkBrownBorder)
            ) {
                Text(stringResource(R.string.save_button), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_button), color = DarkBrownBorder)
            }
        }
    )
}

@Composable
fun ManageScheduleDialog(
    specialist: Specialist,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var scheduleText by remember { mutableStateOf(specialist.schedule) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ButtonCream,
        title = {
            Text(
                text = stringResource(R.string.schedule_dialog_title, specialist.name),
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.working_days_hours),
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                OutlinedTextField(
                    value = scheduleText,
                    onValueChange = { scheduleText = it },
                    label = { Text(stringResource(R.string.label_schedule)) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(scheduleText.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = DarkBrownBorder)
            ) {
                Text(stringResource(R.string.update_button), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_button), color = DarkBrownBorder)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StaffAndReviewsScreenPreview() {
    StaffAndReviewsScreen(
        uiState = SpecialistsUiState(
            isLoading = false,
            specialists = listOf(
                Specialist(1, "Evelyn Vance", "Lead Massage Specialist", 4.5),
                Specialist(2, "Sophia Chen", "Senior Esthetician", 3.9, isActive = false)
            )
        )
    )
}