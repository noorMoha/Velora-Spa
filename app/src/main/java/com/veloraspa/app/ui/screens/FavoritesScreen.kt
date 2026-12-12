package com.veloraspa.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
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
import com.veloraspa.app.data.local.Specialist
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.StarYellow
import com.veloraspa.app.ui.viewmodel.BookingsAndFavoritesUiState
import com.veloraspa.app.ui.viewmodel.BookingsAndFavoritesViewModel
import com.veloraspa.app.ui.viewmodel.FavoritesTab

private val FavoriteHeartRed = Color(0xFFD32F2F)

@Composable
fun FavoritesRoute(
    viewModel: BookingsAndFavoritesViewModel,
    onBackClick: () -> Unit = {},
    onBookServiceClick: (ServiceEntity) -> Unit = {},
    onSelectSpecialistClick: (Specialist) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FavoritesScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTabSelected = viewModel::onFavoritesTabSelected,
        onRemoveServiceClick = viewModel::onRemoveFavoriteService,
        onRemoveSpecialistClick = viewModel::onRemoveFavoriteSpecialist,
        onBookServiceClick = onBookServiceClick,
        onSelectSpecialistClick = onSelectSpecialistClick,
        onMessageShown = viewModel::onMessageShown
    )
}

@Composable
fun FavoritesScreen(
    uiState: BookingsAndFavoritesUiState,
    onBackClick: () -> Unit = {},
    onTabSelected: (FavoritesTab) -> Unit = {},
    onRemoveServiceClick: (ServiceEntity) -> Unit = {},
    onRemoveSpecialistClick: (Specialist) -> Unit = {},
    onBookServiceClick: (ServiceEntity) -> Unit = {},
    onSelectSpecialistClick: (Specialist) -> Unit = {},
    onMessageShown: () -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.messageRes) {
        val messageRes = uiState.messageRes
        if (messageRes != null) {
            snackbarHostState.showSnackbar(context.getString(messageRes))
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
                    text = stringResource(R.string.my_favorites_title),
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
                    textRes = R.string.favorites_tab_services,
                    isSelected = uiState.selectedFavoritesTab == FavoritesTab.SERVICES,
                    onClick = { onTabSelected(FavoritesTab.SERVICES) }
                )
                SpaTabButton(
                    textRes = R.string.favorites_tab_specialists,
                    isSelected = uiState.selectedFavoritesTab == FavoritesTab.SPECIALISTS,
                    onClick = { onTabSelected(FavoritesTab.SPECIALISTS) }
                )
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DarkBrown)
                    }
                }

                uiState.selectedFavoritesTab == FavoritesTab.SERVICES -> {
                    if (uiState.favoriteServices.isEmpty()) {
                        SpaEmptyState(messageRes = R.string.favorites_empty_services)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.favoriteServices, key = { it.id }) { service ->
                                FavoriteServiceCard(
                                    service = service,
                                    onRemoveFavorite = { onRemoveServiceClick(service) },
                                    onBookClick = { onBookServiceClick(service) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (uiState.favoriteSpecialists.isEmpty()) {
                        SpaEmptyState(messageRes = R.string.favorites_empty_specialists)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(uiState.favoriteSpecialists, key = { it.id }) { specialist ->
                                FavoriteSpecialistCard(
                                    specialist = specialist,
                                    onRemoveFavorite = { onRemoveSpecialistClick(specialist) },
                                    onSelectClick = { onSelectSpecialistClick(specialist) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteServiceCard(
    service: ServiceEntity,
    onRemoveFavorite: () -> Unit,
    onBookClick: () -> Unit
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PinkBackground
                    ) {
                        Text(
                            text = service.category,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBrown
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = service.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkBrown
                    )
                }

                IconButton(onClick = onRemoveFavorite) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = stringResource(R.string.favorites_cd_remove),
                        tint = FavoriteHeartRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = service.description,
                fontSize = 13.sp,
                color = DarkBrown.copy(alpha = 0.8f),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.favorites_price_format, service.price.toInt()),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkBrown
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = stringResource(R.string.favorites_cd_duration),
                        tint = SoftBrown,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = service.duration,
                        fontSize = 12.sp,
                        color = SoftBrown
                    )
                }

                Button(
                    onClick = onBookClick,
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBrown),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.book_now),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteSpecialistCard(
    specialist: Specialist,
    onRemoveFavorite: () -> Unit,
    onSelectClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(DarkBrown.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = specialist.name.take(1),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DarkBrown
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = specialist.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkBrown
                )
                Text(
                    text = specialist.specialty,
                    fontSize = 12.sp,
                    color = SoftBrown
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.cd_specialist_rating),
                        tint = StarYellow,
                        modifier = Modifier.size(14.dp)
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

            Column(horizontalAlignment = Alignment.End) {
                IconButton(
                    onClick = onRemoveFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = stringResource(R.string.favorites_cd_remove),
                        tint = FavoriteHeartRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onSelectClick,
                    modifier = Modifier.height(30.dp),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, DarkBrown),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.select_button),
                        color = DarkBrown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesScreenPreview() {
    FavoritesScreen(
        uiState = BookingsAndFavoritesUiState(
            isLoading = false,
            favoriteServices = listOf(
                ServiceEntity(
                    id = "1",
                    name = "Signature Massage",
                    category = "Massage",
                    price = 90.0,
                    duration = "60 min",
                    description = "Experience ultimate relaxation with our signature treatment."
                )
            ),
            favoriteSpecialists = listOf(
                Specialist(id = 1, name = "Evelyn Vance", specialty = "Senior Massage Therapist", rating = 4.9)
            )
        )
    )
}