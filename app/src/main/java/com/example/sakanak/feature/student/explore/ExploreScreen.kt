package com.example.sakanak.feature.student.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.Property
import com.example.sakanak.ui.components.PropertyCard
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.StudentBottomNavBar
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPropertyDetails: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Explore",
                onNotificationClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            StudentBottomNavBar(
                currentRoute = "explore",
                onNavigateToRoute = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakanakColors.BackgroundMain)
                .padding(innerPadding)
        ) {
            // Search Input Row with Filter Count Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = SakanakColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search Cairo, Giza, near Cairo Univ...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = SakanakColors.TextMuted,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = viewModel::onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = SakanakColors.TextPrimary,
                                    fontSize = 13.sp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(SakanakColors.PrimaryDark, RoundedCornerShape(12.dp))
                        .clickable { viewModel.toggleFilterSheet(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        if (uiState.activeFilterCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(16.dp)
                                    .background(SakanakColors.Secondary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.activeFilterCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Controls sub-bar (Sort dropdown, count text, List/Map view toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.border(1.dp, SakanakColors.Border, RoundedCornerShape(20.dp))
                ) {
                    Text(
                        text = "⇅ Recommended",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "${uiState.properties.size} verified stays",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.TextSecondary,
                        fontSize = 12.sp
                    )
                )

                Row(
                    modifier = Modifier
                        .background(SakanakColors.SurfaceSecondary, RoundedCornerShape(20.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (uiState.viewMode == ExploreViewMode.LIST) SakanakColors.PrimaryDark else Color.Transparent,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { viewModel.setViewMode(ExploreViewMode.LIST) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.FormatListBulleted,
                                contentDescription = "List",
                                tint = if (uiState.viewMode == ExploreViewMode.LIST) Color.White else SakanakColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "List",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.viewMode == ExploreViewMode.LIST) Color.White else SakanakColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (uiState.viewMode == ExploreViewMode.MAP) SakanakColors.PrimaryDark else Color.Transparent,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { viewModel.setViewMode(ExploreViewMode.MAP) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = "Map",
                                tint = if (uiState.viewMode == ExploreViewMode.MAP) Color.White else SakanakColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Map",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.viewMode == ExploreViewMode.MAP) Color.White else SakanakColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Active Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipPill(
                    text = "Dokki",
                    isSelected = uiState.selectedAreaFilter == "Dokki",
                    onToggle = { viewModel.toggleAreaFilter("Dokki") }
                )
                FilterChipPill(
                    text = "Under 4,000 EGP",
                    isSelected = uiState.selectedMaxPriceFilter == 4000,
                    onToggle = { viewModel.toggleMaxPriceFilter(4000) }
                )
                FilterChipPill(
                    text = "AC",
                    isSelected = uiState.requiresAcFilter,
                    onToggle = { viewModel.toggleAcFilter() }
                )
                FilterChipPill(
                    text = "Wi-Fi",
                    isSelected = uiState.requiresWifiFilter,
                    onToggle = { viewModel.toggleWifiFilter() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Properties List or Map View
            if (uiState.viewMode == ExploreViewMode.LIST) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    if (uiState.properties.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No properties found",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Try adjusting or clearing your filters.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                TextButton(onClick = viewModel::clearAllFilters) {
                                    Text("Clear All Filters", color = SakanakColors.Primary)
                                }
                            }
                        }
                    } else {
                        uiState.properties.forEach { property ->
                            PropertyCard(
                                property = property,
                                onClick = { onNavigateToPropertyDetails(property.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(property.id) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            } else {
                // Placeholder Map View
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SakanakColors.SurfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Map View • ${uiState.properties.size} Stays Pinpoint",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary
                        )
                    )
                }
            }
        }
    }

    if (uiState.isFilterSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.toggleFilterSheet(false) },
            sheetState = sheetState
        ) {
            FilterBottomSheetContent(
                currentFilters = uiState.filterOptions,
                onApply = { newFilters ->
                    viewModel.applyFilters(newFilters)
                },
                onClear = {
                    viewModel.clearAllFilters()
                }
            )
        }
    }
}

@Composable
fun FilterChipPill(
    text: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SakanakColors.PrimaryLight else Color.White
        ),
        modifier = Modifier
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onToggle() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) SakanakColors.Primary else SakanakColors.TextPrimary,
                    fontSize = 12.sp
                )
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove",
                    tint = SakanakColors.Primary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun FilterBottomSheetContent(
    currentFilters: FilterOptions,
    onApply: (FilterOptions) -> Unit,
    onClear: () -> Unit
) {
    var maxPrice by remember { mutableStateOf(currentFilters.maxPriceEgp ?: 5000) }
    var selectedRoomType by remember { mutableStateOf(currentFilters.roomType ?: "Any") }
    var reqAc by remember { mutableStateOf(currentFilters.requiresAc) }
    var reqWifi by remember { mutableStateOf(currentFilters.requiresWifi) }
    var reqFurnished by remember { mutableStateOf(currentFilters.requiresFurnished) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filter Stays",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            TextButton(onClick = onClear) {
                Text("Reset All", color = SakanakColors.Error)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Max Price
        Text(
            text = "Max Monthly Price: $maxPrice EGP",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(2500, 3500, 4500, 6000).forEach { price ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { maxPrice = price }
                        .border(
                            width = if (maxPrice == price) 1.5.dp else 1.dp,
                            color = if (maxPrice == price) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (maxPrice == price) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "< $price",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (maxPrice == price) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Room Type
        Text(
            text = "Room / Stay Type",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Any", "Entire Apt", "Single Bed", "Shared Bed").forEach { type ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedRoomType = type }
                        .border(
                            width = if (selectedRoomType == type) 1.5.dp else 1.dp,
                            color = if (selectedRoomType == type) SakanakColors.Primary else SakanakColors.Border,
                            shape = RoundedCornerShape(10.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRoomType == type) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = type,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedRoomType == type) SakanakColors.Primary else SakanakColors.TextPrimary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Key Amenities (AC, Wi-Fi, Furnished)
        Text(
            text = "Must-Have Amenities",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChipPill("AC", isSelected = reqAc, onToggle = { reqAc = !reqAc })
            FilterChipPill("Wi-Fi", isSelected = reqWifi, onToggle = { reqWifi = !reqWifi })
            FilterChipPill("Furnished", isSelected = reqFurnished, onToggle = { reqFurnished = !reqFurnished })
        }

        Spacer(modifier = Modifier.height(28.dp))

        SakanakButton(
            text = "Apply Filters",
            onClick = {
                onApply(
                    FilterOptions(
                        maxPriceEgp = maxPrice,
                        roomType = if (selectedRoomType == "Any") null else selectedRoomType,
                        requiresAc = reqAc,
                        requiresWifi = reqWifi,
                        requiresFurnished = reqFurnished
                    )
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
