package com.veloraspa.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veloraspa.app.R
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.EditAddServiceUiState
import com.veloraspa.app.ui.viewmodel.EditAddServiceViewModel
import com.veloraspa.app.util.SpaNotificationHelper

private data class ServiceDrawableOption(
    val label: String,
    @DrawableRes val resId: Int
)

private val availableServiceDrawables = listOf(
    ServiceDrawableOption("Botanical Hair", R.drawable.hair_botanical),
    ServiceDrawableOption("Hair Gloss", R.drawable.hair_gloss),
    ServiceDrawableOption("Rose Facial", R.drawable.facial_rose),
    ServiceDrawableOption("HydraFacial", R.drawable.facial_hydrafacial),
    ServiceDrawableOption("Body Scrub", R.drawable.body_scrub),
    ServiceDrawableOption("Body Tone", R.drawable.body_tone),
    ServiceDrawableOption("Signature Massage", R.drawable.signature_massage),
    ServiceDrawableOption("Massage", R.drawable.massage)
)

private val availableSpecialists = listOf(
    "Any Available Specialist",
    "Sophia Chen",
    "Evelyn Vance",
    "Elena Rostova"
)

@DrawableRes
private fun resolveEditableServiceDrawable(nameInput: String, categoryInput: String): Int {
    val name = nameInput.lowercase()
    val category = categoryInput.lowercase()

    return when {
        "hydrafacial" in name -> R.drawable.facial_hydrafacial
        "rose" in name -> R.drawable.facial_rose
        "facial" in category || "facial" in name -> R.drawable.facial_rose

        "botanical" in name -> R.drawable.hair_botanical
        "gloss" in name || "silk" in name || "scalp" in name -> R.drawable.hair_gloss
        "hair" in category || "hair" in name -> R.drawable.hair_botanical

        "bamboo" in name || "scrub" in name -> R.drawable.body_scrub
        "tone" in name -> R.drawable.body_tone
        "body" in category || "body" in name -> R.drawable.body_tone

        "signature" in name -> R.drawable.signature_massage
        else -> R.drawable.massage
    }
}

@Composable
fun EditAddServiceRoute(
    viewModel: EditAddServiceViewModel,
    onBackClick: () -> Unit,
    onSavedSuccess: () -> Unit,
    onPreviewClick: (String?) -> Unit,
    onChangeImageClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var manualImageRes by rememberSaveable { mutableStateOf<Int?>(null) }
    var showImageDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            val actionText = if (uiState.isEditMode) "updated" else "added"
            val serviceName = uiState.name.ifBlank { "Service" }
            SpaNotificationHelper.showImportantNotification(
                context = context,
                title = "Velora Spa • Service Saved",
                message = "$serviceName has been $actionText successfully."
            )
            viewModel.consumeSavedEvent()
            onSavedSuccess()
        }
    }

    if (showImageDialog) {
        AlertDialog(
            onDismissRequest = { showImageDialog = false },
            title = {
                Text(
                    text = "Select Service Image",
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableServiceDrawables.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    manualImageRes = option.resId
                                    showImageDialog = false
                                    onChangeImageClick()
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = option.resId),
                                contentDescription = option.label,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkBrown
                            )
                        }
                    }

                    if (manualImageRes != null) {
                        TextButton(
                            onClick = {
                                manualImageRes = null
                                showImageDialog = false
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = "Reset to Auto (Category)",
                                color = SoftBrown
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageDialog = false }) {
                    Text(
                        text = "Close",
                        color = DarkBrown,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    EditAddServiceScreen(
        uiState = uiState,
        selectedImageRes = manualImageRes,
        onBackClick = onBackClick,
        onSaveClick = viewModel::saveService,
        onPreviewClick = { onPreviewClick(uiState.serviceId) },
        onChangeImageClick = { showImageDialog = true },
        onNameChange = viewModel::onNameChange,
        onPriceChange = viewModel::onPriceChange,
        onDurationChange = viewModel::onDurationChange,
        onCategoryChange = viewModel::onCategoryChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onFeaturedChange = viewModel::onFeaturedChange,
        onActiveChange = viewModel::onActiveChange,
        onSpecialistChange = viewModel::onSpecialistChange
    )
}

@Composable
fun EditAddServiceScreen(
    uiState: EditAddServiceUiState,
    @DrawableRes selectedImageRes: Int? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onPreviewClick: () -> Unit = {},
    onChangeImageClick: () -> Unit = {},
    onNameChange: (String) -> Unit = {},
    onPriceChange: (String) -> Unit = {},
    onDurationChange: (String) -> Unit = {},
    onCategoryChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onFeaturedChange: (Boolean) -> Unit = {},
    onActiveChange: (Boolean) -> Unit = {},
    onSpecialistChange: (String) -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Surface
        }

        val serviceImageRes = selectedImageRes ?: resolveEditableServiceDrawable(
            nameInput = uiState.name,
            categoryInput = uiState.category
        )
        var specialistExpanded by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onBackClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back_button_desc),
                        tint = DarkBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Text(
                    text = stringResource(
                        if (uiState.isEditMode) R.string.edit_service_title
                        else R.string.add_service_title
                    ),
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Medium,
                    color = SoftBrown,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = serviceImageRes),
                    contentDescription = stringResource(R.string.service_image_label),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Button(
                    onClick = onChangeImageClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .height(34.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.change_image),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ServiceInputField(
                label = stringResource(R.string.service_name_label),
                value = uiState.name,
                onValueChange = onNameChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ServiceInputField(
                        label = stringResource(R.string.price_label),
                        value = uiState.priceText,
                        onValueChange = onPriceChange
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    ServiceInputField(
                        label = stringResource(R.string.duration_minutes_label),
                        value = uiState.duration,
                        onValueChange = onDurationChange
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ServiceInputField(
                label = stringResource(R.string.category_label),
                value = uiState.category,
                onValueChange = onCategoryChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.description_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.secondary
                    ),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.featured_service_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = uiState.isFeatured,
                            onCheckedChange = onFeaturedChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.secondary,
                                checkedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.yes_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Column {
                    Text(
                        text = stringResource(R.string.available_active_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = uiState.isActive,
                            onCheckedChange = onActiveChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.secondary,
                                checkedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.yes_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.assign_specialist_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.selectedSpecialist.ifBlank { availableSpecialists.first() },
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { specialistExpanded = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledTextColor = MaterialTheme.colorScheme.onBackground,
                            disabledBorderColor = MaterialTheme.colorScheme.secondary,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onBackground
                        ),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.dropdown_icon_desc),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )

                    DropdownMenu(
                        expanded = specialistExpanded,
                        onDismissRequest = { specialistExpanded = false }
                    ) {
                        availableSpecialists.forEach { specialist ->
                            DropdownMenuItem(
                                text = { Text(specialist) },
                                onClick = {
                                    onSpecialistChange(specialist)
                                    specialistExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSaveClick,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            ) {
                Text(
                    text = stringResource(R.string.save_changes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onPreviewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            ) {
                Text(
                    text = stringResource(R.string.preview_button),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ServiceInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditAddServicePreview() {
    VeloraspaTheme {
        EditAddServiceScreen(
            uiState = EditAddServiceUiState(
                isEditMode = true,
                name = "Signature Massage",
                priceText = "90.0",
                duration = "60 min",
                category = "Massage",
                description = "Experience ultimate relaxation with our signature treatment, combining Swedish and deep tissue techniques.",
                isActive = true,
                isFeatured = true
            )
        )
    }
}