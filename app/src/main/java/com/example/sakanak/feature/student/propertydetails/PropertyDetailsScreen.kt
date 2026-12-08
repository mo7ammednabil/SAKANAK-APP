package com.example.sakanak.feature.student.propertydetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Desk
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SmokeFree
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.R
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.StudentTopAppBar
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun PropertyDetailsScreen(
    viewModel: PropertyDetailsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val property = uiState.property

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            StudentTopAppBar(
                title = "SAKANAK",
                subtitle = "Property Details",
                showBackButton = true,
                onBackClick = onNavigateBack,
                onProfileClick = onNavigateToProfile
            )
        },
        bottomBar = {
            if (property != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    SakanakButton(
                        text = if (uiState.isRequestSubmitted) "Request Sent (Pending Approval)" else "Send Booking Request",
                        showArrow = false,
                        enabled = !uiState.isRequestSubmitted,
                        onClick = viewModel::sendBookingRequest
                    )
                }
            }
        }
    ) { innerPadding ->
        if (property == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading property details...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SakanakColors.BackgroundMain)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Header Image Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    if (property.images.isNotEmpty()) {
                        AsyncImage(
                            model = property.images.first(),
                            contentDescription = property.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.onboarding1),
                            contentDescription = property.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (property.isVerified) {
                        SakanakBadge(
                            text = "Verified Listing",
                            icon = Icons.Filled.CheckCircle,
                            containerColor = SakanakColors.PrimaryDark,
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "1 / 3",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(36.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            Icon(
                                imageVector = if (property.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (property.isFavorite) Color.Red else SakanakColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price & Title Header Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${formatPrice(property.priceEgp)} EGP",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 22.sp
                                    )
                                )
                                Text(
                                    text = "/ ${property.pricePeriod}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SakanakColors.TextSecondary,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                                )
                            }

                            property.badgeText?.let { badge ->
                                SakanakBadge(
                                    text = badge,
                                    containerColor = SakanakColors.SecondaryLight,
                                    contentColor = SakanakColors.Secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = property.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 18.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = SakanakColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = property.distanceText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SakanakColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Specs Grid (Bedrooms, Beds, Bath, Max Capacity)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecBox("${property.bedroomsCount}\nBedrooms", Icons.Filled.DoorFront, Modifier.weight(1f))
                    SpecBox("${property.bedsCount}\nBeds", Icons.Filled.Bed, Modifier.weight(1f))
                    SpecBox("${property.bathroomsCount}\nBath", Icons.Filled.Bathtub, Modifier.weight(1f))
                    SpecBox("Max ${property.capacity}\nCapacity", Icons.Filled.Groups, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Available Beds Selector Section
                Text(
                    text = "Available Beds",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 16.sp
                    )
                )
                Text(
                    text = "Select a bed to book",
                    style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
                )

                Spacer(modifier = Modifier.height(10.dp))

                property.availableBeds.forEach { bed ->
                    val isSelected = uiState.selectedBed?.id == bed.id
                    BedSelectorCard(
                        bed = bed,
                        isSelected = isSelected,
                        onSelect = { viewModel.selectBed(bed) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Amenities Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Amenities",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SakanakBadge("Wi-Fi", icon = Icons.Filled.Wifi)
                            SakanakBadge("AC", icon = Icons.Outlined.AcUnit)
                            SakanakBadge("Washing Machine", icon = Icons.Filled.LocalLaundryService)
                            SakanakBadge("Desk", icon = Icons.Filled.Desk)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // House Rules Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "House Rules",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        property.houseRules.forEach { rule ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = SakanakColors.Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = SakanakColors.TextPrimary,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Landlord Card
                property.landlord?.let { landlord ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(SakanakDimens.BorderWidth, SakanakColors.Border, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(SakanakColors.PrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = SakanakColors.Primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = landlord.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                        )
                                        if (landlord.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Verified",
                                                tint = SakanakColors.Primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${landlord.responseRate} • ${landlord.responseTime}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SakanakColors.TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    )
                                }

                                SakanakBadge("Verified", containerColor = SakanakColors.PrimaryLight, contentColor = SakanakColors.Primary)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Locked Contact Banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SakanakColors.PrimaryLight, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = SakanakColors.Primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Phone number & direct chat unlock after booking approval.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SakanakColors.Primary,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                uiState.requestMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SakanakColors.SecondaryLight, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = SakanakColors.Secondary,
                                fontSize = 13.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SpecBox(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(80.dp)
            .border(1.dp, SakanakColors.Border, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SakanakColors.Primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun BedSelectorCard(
    bed: AvailableBed,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val containerColor = when {
        bed.isOccupied -> SakanakColors.SurfaceSecondary
        isSelected -> SakanakColors.PrimaryLight
        else -> Color.White
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !bed.isOccupied) { onSelect() }
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (bed.isOccupied) Color.White else SakanakColors.PrimaryLight,
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bed,
                        contentDescription = null,
                        tint = if (bed.isOccupied) SakanakColors.TextMuted else SakanakColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = bed.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (bed.isOccupied) SakanakColors.TextMuted else SakanakColors.TextPrimary,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = if (bed.isOccupied) "Occupied" else "Available now",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (bed.isOccupied) SakanakColors.TextMuted else SakanakColors.Secondary,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            if (bed.isOccupied) {
                SakanakBadge(
                    text = "Taken",
                    containerColor = SakanakColors.SurfaceSecondary,
                    contentColor = SakanakColors.TextMuted
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatPrice(bed.priceEgp)} EGP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.TextPrimary,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected) SakanakColors.Primary else SakanakColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatPrice(price: Int): String {
    return String.format("%,d", price)
}
