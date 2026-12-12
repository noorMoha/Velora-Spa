package com.veloraspa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veloraspa.app.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StaffProfileScreen(
    staffName: String = "Sophia Chen",
    staffRole: String = "Senior Esthetician",
    ratingText: String = "3.9 (93 reviews)",
    experienceText: String = "6+ Years Experience",
    aboutText: String = "Sophia is a passionate and certified esthetician with over 6 years of experience in facial and skincare treatments. She believes in a personalized approach to beauty and wellness, helping each client feel relaxed, confident, and radiant.",
    specialties: List<String> = listOf(
        "Facial Treatment",
        "Skin Rejuvenation",
        "Anti-Aging",
        "Relaxation Massage",
        "Body Scrub",
        "Acne Care"
    ),
    workingHours: String = "Mon - Sat, 9:00 AM - 6:00 PM",
    phone: String = "+966 5437 68321",
    email: String = "sophia@veloraspa.com",
    languages: String = "English, Arabic",
    profileImageRes: Int? = null,
    onBackClick: () -> Unit = {},
    onViewScheduleClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var currentName by remember(staffName) { mutableStateOf(staffName) }
    var currentRole by remember(staffRole) { mutableStateOf(staffRole) }
    var currentAbout by remember(aboutText) { mutableStateOf(aboutText) }
    var currentHours by remember(workingHours) { mutableStateOf(workingHours) }
    var currentPhone by remember(phone) { mutableStateOf(phone) }
    var currentEmail by remember(email) { mutableStateOf(email) }
    var currentLanguages by remember(languages) { mutableStateOf(languages) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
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
                    contentDescription = "Back",
                    tint = DarkBrown,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = "Staff Profile",
                fontSize = 18.sp,
                fontStyle = FontStyle.Normal,
                fontWeight = FontWeight.Medium,
                color = SoftBrown,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (profileImageRes != null) {
                Image(
                    painter = painterResource(id = profileImageRes),
                    contentDescription = currentName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .border(3.dp, SoftBrown, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(CardBackground)
                        .border(3.dp, SoftBrown, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentName.take(2).uppercase(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkBrown
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = currentName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )
                Text(
                    text = currentRole,
                    fontSize = 14.sp,
                    color = DarkBrown
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, SoftBrown.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = StarYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = ratingText,
                            fontSize = 12.sp,
                            color = DarkBrown
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, SoftBrown.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkOutline,
                            contentDescription = "Experience",
                            tint = SoftBrown,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = experienceText,
                            fontSize = 12.sp,
                            color = DarkBrown
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(2.dp, DarkBrown)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "About",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )
                Text(
                    text = currentAbout,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = DarkBrown
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(2.dp, DarkBrown)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Specialties & Services",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    specialties.forEach { specialty ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftBrown.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = specialty,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkBrown,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(2.dp, DarkBrown)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Schedule & Contact",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )

                ContactDetailRow(
                    icon = Icons.Outlined.Schedule,
                    label = "Working Hours: ",
                    value = currentHours
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Phone,
                    label = "Phone: ",
                    value = currentPhone
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Email,
                    label = "Email: ",
                    value = currentEmail
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Language,
                    label = "Languages: ",
                    value = currentLanguages
                )
            }
        }

        OutlinedButton(
            onClick = {
                showScheduleDialog = true
                onViewScheduleClick()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = CircleShape,
            border = BorderStroke(2.dp, DarkBrown),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardBackground,
                contentColor = DarkBrown
            )
        ) {
            Text(
                text = "View Schedule",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        OutlinedButton(
            onClick = {
                showEditProfileDialog = true
                onEditProfileClick()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = CircleShape,
            border = BorderStroke(2.dp, DarkBrown),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardBackground,
                contentColor = DarkBrown
            )
        ) {
            Text(
                text = "Edit Profile",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkBrown,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Logout",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showScheduleDialog) {
        var draftHours by remember(currentHours) { mutableStateOf(currentHours) }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = CardBackground,
            title = {
                Text(
                    text = "Working Schedule",
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Specialist: $currentName",
                        fontSize = 13.sp,
                        color = DarkBrown
                    )
                    OutlinedTextField(
                        value = draftHours,
                        onValueChange = { draftHours = it },
                        label = { Text("Working Hours") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftHours.isNotBlank()) {
                            currentHours = draftHours.trim()
                        }
                        showScheduleDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBrown)
                ) {
                    Text("Save", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Close", color = DarkBrown)
                }
            }
        )
    }

    if (showEditProfileDialog) {
        var draftName by remember(currentName) { mutableStateOf(currentName) }
        var draftRole by remember(currentRole) { mutableStateOf(currentRole) }
        var draftAbout by remember(currentAbout) { mutableStateOf(currentAbout) }
        var draftPhone by remember(currentPhone) { mutableStateOf(currentPhone) }
        var draftEmail by remember(currentEmail) { mutableStateOf(currentEmail) }
        var draftLanguages by remember(currentLanguages) { mutableStateOf(currentLanguages) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = CardBackground,
            title = {
                Text(
                    text = "Edit Staff Profile",
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = { Text("Full Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = draftRole,
                        onValueChange = { draftRole = it },
                        label = { Text("Role / Specialty") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = draftAbout,
                        onValueChange = { draftAbout = it },
                        label = { Text("About") },
                        maxLines = 3
                    )
                    OutlinedTextField(
                        value = draftPhone,
                        onValueChange = { draftPhone = it },
                        label = { Text("Phone") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = draftEmail,
                        onValueChange = { draftEmail = it },
                        label = { Text("Email") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = draftLanguages,
                        onValueChange = { draftLanguages = it },
                        label = { Text("Languages") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.isNotBlank()) currentName = draftName.trim()
                        if (draftRole.isNotBlank()) currentRole = draftRole.trim()
                        if (draftAbout.isNotBlank()) currentAbout = draftAbout.trim()
                        if (draftPhone.isNotBlank()) currentPhone = draftPhone.trim()
                        if (draftEmail.isNotBlank()) currentEmail = draftEmail.trim()
                        if (draftLanguages.isNotBlank()) currentLanguages = draftLanguages.trim()
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBrown)
                ) {
                    Text("Save Changes", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = DarkBrown)
                }
            }
        )
    }
}

@Composable
private fun ContactDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = SoftBrown,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "$label$value",
            fontSize = 12.sp,
            color = DarkBrown
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StaffProfileScreenPreview() {
    VeloraspaTheme {
        StaffProfileScreen()
    }
}