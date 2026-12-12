package com.veloraspa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.mutableStateListOf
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

data class StaffMemberProfile(
    val id: String,
    val name: String,
    val role: String,
    val ratingText: String,
    val experienceText: String,
    val aboutText: String,
    val specialties: List<String>,
    val workingHours: String,
    val phone: String,
    val email: String,
    val languages: String,
    val profileImageRes: Int? = null
)

private fun defaultStaffList(
    staffName: String,
    staffRole: String,
    ratingText: String,
    experienceText: String,
    aboutText: String,
    specialties: List<String>,
    workingHours: String,
    phone: String,
    email: String,
    languages: String,
    profileImageRes: Int?
): List<StaffMemberProfile> = listOf(
    StaffMemberProfile(
        id = "sophia",
        name = staffName,
        role = staffRole,
        ratingText = ratingText,
        experienceText = experienceText,
        aboutText = aboutText,
        specialties = specialties,
        workingHours = workingHours,
        phone = phone,
        email = email,
        languages = languages,
        profileImageRes = profileImageRes
    ),
    StaffMemberProfile(
        id = "evelyn",
        name = "Evelyn Vance",
        role = "Lead Massage Therapist",
        ratingText = "4.8 (112 reviews)",
        experienceText = "8+ Years Experience",
        aboutText = "Evelyn specializes in deep tissue, Swedish, and aromatherapy massage designed to release muscle tension and restore calm balance.",
        specialties = listOf("Deep Tissue", "Swedish Massage", "Aromatherapy", "Hot Stone"),
        workingHours = "Sun - Thu, 10:00 AM - 7:00 PM",
        phone = "+966 5437 68322",
        email = "evelyn@veloraspa.com",
        languages = "English, Arabic",
        profileImageRes = null
    ),
    StaffMemberProfile(
        id = "elena",
        name = "Elena Rostova",
        role = "Hair & Scalp Specialist",
        ratingText = "4.7 (78 reviews)",
        experienceText = "5+ Years Experience",
        aboutText = "Elena focuses on botanical hair repair, glossing treatments, and soothing scalp therapies tailored to different hair textures.",
        specialties = listOf("Botanical Hair Repair", "Hair Gloss", "Scalp Care", "Silk Blowout"),
        workingHours = "Mon - Sat, 11:00 AM - 8:00 PM",
        phone = "+966 5437 68323",
        email = "elena@veloraspa.com",
        languages = "English, Arabic",
        profileImageRes = null
    )
)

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
    val staffProfiles = remember(staffName, staffRole, email) {
        mutableStateListOf<StaffMemberProfile>().apply {
            addAll(
                defaultStaffList(
                    staffName = staffName,
                    staffRole = staffRole,
                    ratingText = ratingText,
                    experienceText = experienceText,
                    aboutText = aboutText,
                    specialties = specialties,
                    workingHours = workingHours,
                    phone = phone,
                    email = email,
                    languages = languages,
                    profileImageRes = profileImageRes
                )
            )
        }
    }
    var selectedIndex by remember { mutableStateOf(0) }
    val activeStaff = staffProfiles.getOrElse(selectedIndex) { staffProfiles.first() }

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

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(staffProfiles, key = { _, item -> item.id }) { index, member ->
                val isSelected = index == selectedIndex
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedIndex = index },
                    label = {
                        Text(
                            text = member.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DarkBrown,
                        selectedLabelColor = Color.White,
                        containerColor = CardBackground,
                        labelColor = DarkBrown
                    ),
                    border = BorderStroke(1.dp, DarkBrown.copy(alpha = 0.4f))
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (activeStaff.profileImageRes != null) {
                Image(
                    painter = painterResource(id = activeStaff.profileImageRes),
                    contentDescription = activeStaff.name,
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
                        text = activeStaff.name.take(2).uppercase(),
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
                    text = activeStaff.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkBrown
                )
                Text(
                    text = activeStaff.role,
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
                            text = activeStaff.ratingText,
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
                            text = activeStaff.experienceText,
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
                    text = activeStaff.aboutText,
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
                    activeStaff.specialties.forEach { specialty ->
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
                    value = activeStaff.workingHours
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Phone,
                    label = "Phone: ",
                    value = activeStaff.phone
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Email,
                    label = "Email: ",
                    value = activeStaff.email
                )
                ContactDetailRow(
                    icon = Icons.Outlined.Language,
                    label = "Languages: ",
                    value = activeStaff.languages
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
        var draftHours by remember(activeStaff.id, activeStaff.workingHours) {
            mutableStateOf(activeStaff.workingHours)
        }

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
                        text = "Specialist: ${activeStaff.name}",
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
                        if (draftHours.isNotBlank() && selectedIndex in staffProfiles.indices) {
                            staffProfiles[selectedIndex] = activeStaff.copy(
                                workingHours = draftHours.trim()
                            )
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
        var draftName by remember(activeStaff.id, activeStaff.name) {
            mutableStateOf(activeStaff.name)
        }
        var draftRole by remember(activeStaff.id, activeStaff.role) {
            mutableStateOf(activeStaff.role)
        }
        var draftAbout by remember(activeStaff.id, activeStaff.aboutText) {
            mutableStateOf(activeStaff.aboutText)
        }
        var draftPhone by remember(activeStaff.id, activeStaff.phone) {
            mutableStateOf(activeStaff.phone)
        }
        var draftEmail by remember(activeStaff.id, activeStaff.email) {
            mutableStateOf(activeStaff.email)
        }
        var draftLanguages by remember(activeStaff.id, activeStaff.languages) {
            mutableStateOf(activeStaff.languages)
        }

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
                        if (selectedIndex in staffProfiles.indices) {
                            staffProfiles[selectedIndex] = activeStaff.copy(
                                name = draftName.trim().ifBlank { activeStaff.name },
                                role = draftRole.trim().ifBlank { activeStaff.role },
                                aboutText = draftAbout.trim().ifBlank { activeStaff.aboutText },
                                phone = draftPhone.trim().ifBlank { activeStaff.phone },
                                email = draftEmail.trim().ifBlank { activeStaff.email },
                                languages = draftLanguages.trim().ifBlank { activeStaff.languages }
                            )
                        }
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