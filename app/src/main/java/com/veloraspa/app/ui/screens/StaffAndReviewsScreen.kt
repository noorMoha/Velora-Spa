package com.veloraspa.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.veloraspa.app.R
import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.StarYellow
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.SpecialistViewModel
import com.veloraspa.app.ui.viewmodel.SpecialistsUiState
import com.veloraspa.app.util.SpaNotificationHelper

private val ButtonCream = Color(0xFFFAF6E8)
private val ActiveGreenBg = Color(0xFFC8E6C9)
private val ActiveGreenBorder = Color(0xFF66BB6A)
private val AwayPinkBg = Color(0xFFF49FB0)
private val AwayPinkBorder = Color(0xFFC25E70)
private val RatingPillBg = Color(0xFFF5DDE3)

internal object SpecialistPhotoStore {
    private const val PREFS_NAME = "velora_specialist_photos"

    fun savePhoto(context: Context, specialistName: String, photoValue: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = "photo_${specialistName.trim().lowercase()}"
        if (photoValue.isNullOrBlank()) {
            prefs.edit().remove(key).apply()
        } else {
            prefs.edit().putString(key, photoValue).apply()
        }
    }

    fun getPhoto(context: Context, specialistName: String): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("photo_${specialistName.trim().lowercase()}", null)
    }

    @DrawableRes
    fun resolvePresetDrawable(photoValue: String?): Int? {
        return when (photoValue) {
            "preset:evelyn" -> R.drawable.specialist_evelyn
            "preset:sophia" -> R.drawable.specialist_sophia
            "preset:elena" -> R.drawable.specialist_elena
            else -> null
        }
    }
}

@Composable
internal fun rememberUriImageBitmap(uriString: String?): ImageBitmap? {
    val context = LocalContext.current
    return remember(uriString) {
        if (uriString.isNullOrBlank() || uriString.startsWith("preset:")) {
            null
        } else {
            try {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }
}

@Composable
internal fun SpecialistAvatarBox(
    specialistName: String,
    size: Dp,
    borderWidth: Dp = 2.dp
) {
    val context = LocalContext.current
    val savedPhoto = remember(specialistName) {
        SpecialistPhotoStore.getPhoto(context, specialistName)
    }
    val presetRes = SpecialistPhotoStore.resolvePresetDrawable(savedPhoto)
        ?: getSpecialistDrawable(specialistName)
    val uriBitmap = rememberUriImageBitmap(savedPhoto)

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(DarkBrown.copy(alpha = 0.15f))
            .border(borderWidth, DarkBrown, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            uriBitmap != null -> {
                Image(
                    bitmap = uriBitmap,
                    contentDescription = specialistName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            presetRes != null -> {
                Image(
                    painter = painterResource(id = presetRes),
                    contentDescription = specialistName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = specialistName,
                    modifier = Modifier.size(size * 0.58f),
                    tint = DarkBrown
                )
            }
        }
    }
}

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
        onAddSpecialist = { name, specialty, schedule, isActive, photoValue ->
            SpecialistPhotoStore.savePhoto(context, name, photoValue)
            viewModel.onAddSpecialist(name, specialty, schedule, isActive)
        },
        onEditSpecialist = { specialist, name, specialty, schedule, isActive, photoValue ->
            SpecialistPhotoStore.savePhoto(context, name, photoValue)
            viewModel.onEditSpecialist(specialist, name, specialty, schedule, isActive)
        },
        onUpdateSchedule = { specialist, newSchedule ->
            viewModel.onUpdateSchedule(specialist, newSchedule)
        },
        onToggleStatus = { specialist ->
            viewModel.onToggleStatus(specialist)
        },
        onMessageShown = { viewModel.onMessageShown() }
    )
}

@Composable
fun StaffAndReviewsScreen(
    uiState: SpecialistsUiState,
    onBackClick: () -> Unit = {},
    onAddSpecialist: (String, String, String, Boolean, String?) -> Unit = { _, _, _, _, _ -> },
    onEditSpecialist: (Specialist, String, String, String, Boolean, String?) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateSchedule: (Specialist, String) -> Unit = { _, _ -> },
    onToggleStatus: (Specialist) -> Unit = {},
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
                        tint = DarkBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.admin_specialists_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown,
                    fontSize = 20.sp,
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
                    contentColor = DarkBrown
                ),
                border = BorderStroke(2.dp, DarkBrown)
            ) {
                Text(
                    text = stringResource(R.string.add_new_specialist_btn),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DarkBrown)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.specialists, key = { it.id }) { specialist ->
                        SpecialistAdminCard(
                            specialist = specialist,
                            onEditClick = { editingSpecialist = specialist },
                            onManageScheduleClick = { schedulingSpecialist = specialist },
                            onToggleStatusClick = { onToggleStatus(specialist) }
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
            onSave = { name, specialty, schedule, isActive, photoValue ->
                onAddSpecialist(name, specialty, schedule, isActive, photoValue)
                showAddDialog = false
            }
        )
    }

    editingSpecialist?.let { current ->
        SpecialistFormDialog(
            title = stringResource(R.string.dialog_edit_specialist),
            initialSpecialist = current,
            onDismiss = { editingSpecialist = null },
            onSave = { name, specialty, schedule, isActive, photoValue ->
                onEditSpecialist(current, name, specialty, schedule, isActive, photoValue)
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
    onManageScheduleClick: () -> Unit,
    onToggleStatusClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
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
                SpecialistAvatarBox(
                    specialistName = specialist.name,
                    size = 72.dp,
                    borderWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = specialist.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = specialist.specialty,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 13.sp,
                        color = DarkBrown.copy(alpha = 0.8f)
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
                            tint = StarYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = specialist.rating.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBrown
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
                            append(" ")
                        }
                        append(specialist.schedule)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    color = DarkBrown,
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
                        .clickable { onToggleStatusClick() }
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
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
                        contentColor = DarkBrown
                    ),
                    border = BorderStroke(1.5.dp, DarkBrown)
                ) {
                    Text(
                        text = stringResource(R.string.edit_button),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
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
                        contentColor = DarkBrown
                    ),
                    border = BorderStroke(1.5.dp, DarkBrown)
                ) {
                    Text(
                        text = stringResource(R.string.manage_schedule_button),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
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
    onSave: (name: String, specialty: String, schedule: String, isActive: Boolean, photoValue: String?) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialSpecialist?.name ?: "") }
    var specialty by remember { mutableStateOf(initialSpecialist?.specialty ?: "") }
    var schedule by remember {
        mutableStateOf(initialSpecialist?.schedule ?: "Sun - Thu, 9:00 AM - 5:00 PM")
    }
    var isActive by remember { mutableStateOf(initialSpecialist?.isActive ?: true) }
    var selectedPhoto by remember {
        mutableStateOf(
            initialSpecialist?.let { SpecialistPhotoStore.getPhoto(context, it.name) }
        )
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            selectedPhoto = uri.toString()
        }
    }

    val previewBitmap = rememberUriImageBitmap(selectedPhoto)
    val previewPreset = SpecialistPhotoStore.resolvePresetDrawable(selectedPhoto)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ButtonCream,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkBrown
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(DarkBrown.copy(alpha = 0.15f))
                            .border(1.5.dp, DarkBrown, CircleShape)
                            .clickable { imagePickerLauncher.launch(arrayOf("image/*")) },
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            previewBitmap != null -> {
                                Image(
                                    bitmap = previewBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            previewPreset != null -> {
                                Image(
                                    painter = painterResource(id = previewPreset),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = "Add Photo",
                                    tint = DarkBrown,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch(arrayOf("image/*")) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DarkBrown),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Choose Photo",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBrown
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val presets = listOf(
                                "preset:evelyn" to R.drawable.specialist_evelyn,
                                "preset:sophia" to R.drawable.specialist_sophia,
                                "preset:elena" to R.drawable.specialist_elena
                            )
                            presets.forEach { (key, resId) ->
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selectedPhoto == key) 2.dp else 1.dp,
                                            color = if (selectedPhoto == key) DarkBrown else DarkBrown.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedPhoto = key }
                                )
                            }
                        }
                    }
                }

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
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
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
                        onSave(name.trim(), specialty.trim(), schedule.trim(), isActive, selectedPhoto)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkBrown)
            ) {
                Text(stringResource(R.string.save_button), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_button), color = DarkBrown)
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
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkBrown,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.working_days_hours),
                    fontSize = 13.sp,
                    color = DarkBrown.copy(alpha = 0.8f)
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
                colors = ButtonDefaults.buttonColors(containerColor = DarkBrown)
            ) {
                Text(stringResource(R.string.update_button), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_button), color = DarkBrown)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StaffAndReviewsScreenPreview() {
    VeloraspaTheme {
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
}