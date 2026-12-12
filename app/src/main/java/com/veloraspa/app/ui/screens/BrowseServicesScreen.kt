package com.veloraspa.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veloraspa.app.R
import com.veloraspa.app.data.local.ServiceEntity
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.BrowseServicesUiState
import com.veloraspa.app.ui.viewmodel.BrowseServicesViewModel

private val SpaRoseBackground = Color(0xFFF6E8EA)
private val SpaCardCream = Color(0xFFECE3D2)
private val SpaChipUnselected = Color(0xFFF3E2DC)
private val SpaEspressoPrimary = Color(0xFF5A3825)
private val SpaInkDark = Color(0xFF231F20)
private val SpaInkMuted = Color(0xFF5A524E)

@Composable
fun BrowseServicesRoute(
    viewModel: BrowseServicesViewModel,
    onBackClick: () -> Unit,
    onBookService: (ServiceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BrowseServicesScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onClearSearch = viewModel::onClearSearch,
        onCategorySelected = viewModel::onCategorySelected,
        onToggleBookmark = viewModel::onToggleBookmark,
        onBookService = onBookService,
        modifier = modifier
    )
}

@Composable
fun BrowseServicesScreen(
    uiState: BrowseServicesUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onBookService: (ServiceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpaRoseBackground)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp)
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
                text = stringResource(R.string.browse_services_title),
                fontSize = 18.sp,
                fontStyle = FontStyle.Normal,
                fontWeight = FontWeight.Medium,
                color = SoftBrown,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.browse_services_cd_search),
                    tint = SpaInkDark
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = onClearSearch) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = SpaInkDark
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = SpaInkDark,
                unfocusedBorderColor = SpaInkDark.copy(alpha = 0.7f),
                focusedTextColor = SpaInkDark,
                unfocusedTextColor = SpaInkDark,
                cursorColor = SpaEspressoPrimary
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.browse_services_categories),
            style = MaterialTheme.typography.titleSmall,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = SpaInkDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(uiState.categories, key = { it }) { category ->
                val isSelected = uiState.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategorySelected(category) },
                    label = {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = if (isSelected) null else BorderStroke(1.dp, SpaChipUnselected),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SpaChipUnselected,
                        labelColor = SpaInkDark,
                        selectedContainerColor = SpaEspressoPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SpaEspressoPrimary)
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpaInkMuted
                    )
                }
            }

            uiState.filteredServices.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.browse_services_no_matches),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpaInkMuted
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(uiState.filteredServices, key = { it.id }) { service ->
                        val isBookmarked = service.id in uiState.bookmarkedServiceIds
                        ServiceBrowseCard(
                            service = service,
                            isBookmarked = isBookmarked,
                            onToggleBookmark = { onToggleBookmark(service.id) },
                            onBookClick = { onBookService(service) }
                        )
                    }
                }
            }
        }
    }
}

@DrawableRes
private fun resolveServiceDrawable(service: ServiceEntity): Int {
    val name = service.name.lowercase()
    val category = service.category.lowercase()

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
private fun ServiceBrowseCard(
    service: ServiceEntity,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBookClick: () -> Unit
) {
    val imageRes = resolveServiceDrawable(service)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, SpaInkDark.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = SpaCardCream)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 96.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SpaChipUnselected)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = service.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SpaInkDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = stringResource(
                                if (isBookmarked) {
                                    R.string.browse_services_cd_bookmark_remove
                                } else {
                                    R.string.browse_services_cd_bookmark_add
                                },
                                service.name
                            ),
                            tint = SpaInkDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(
                        R.string.browse_services_card_meta_format,
                        service.description,
                        service.duration,
                        service.price.toInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = SpaInkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onBookClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpaEspressoPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.book_now),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun BrowseServicesScreenPreview() {
    VeloraspaTheme {
        BrowseServicesScreen(
            uiState = BrowseServicesUiState(
                isLoading = false,
                services = listOf(
                    ServiceEntity(
                        id = "1",
                        name = "Signature Massage",
                        category = "Massage",
                        price = 120.0,
                        duration = "60 min",
                        description = "Full-body relaxation massage",
                        isActive = true
                    ),
                    ServiceEntity(
                        id = "2",
                        name = "HydraFacial Glow",
                        category = "Facial",
                        price = 95.0,
                        duration = "45 min",
                        description = "Deep hydration and cleansing facial",
                        isActive = true
                    )
                ),
                filteredServices = listOf(
                    ServiceEntity(
                        id = "1",
                        name = "Signature Massage",
                        category = "Massage",
                        price = 120.0,
                        duration = "60 min",
                        description = "Full-body relaxation massage",
                        isActive = true
                    ),
                    ServiceEntity(
                        id = "2",
                        name = "HydraFacial Glow",
                        category = "Facial",
                        price = 95.0,
                        duration = "45 min",
                        description = "Deep hydration and cleansing facial",
                        isActive = true
                    )
                ),
                categories = listOf("All", "Massage", "Facial")
            ),
            onBackClick = {},
            onSearchQueryChange = {},
            onClearSearch = {},
            onCategorySelected = {},
            onToggleBookmark = {},
            onBookService = {}
        )
    }
}