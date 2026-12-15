package com.example.sakanak.feature.owner.addproperty

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.content.Context
import android.location.LocationManager
import android.net.Uri
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.R
import com.example.sakanak.core.common.Constants
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.ui.components.OwnerTopAppBar
import com.example.sakanak.ui.components.SakanakBadge
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakSecondaryButton
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakComponentShapes
import com.example.sakanak.ui.theme.SakanakDimens

private val stepTitles = listOf(
    "Basic Info",
    "Location",
    "Rooms & Beds",
    "Amenities",
    "House Rules",
    "Photos & Review"
)

private val availableAmenities = listOf(
    "Wi-Fi",
    "AC",
    "Washing Machine",
    "Desk",
    "Kitchen",
    "Balcony",
    "Elevator",
    "Fridge"
)

private val commonHouseRules = listOf(
    "No smoking inside",
    "Quiet hours after 11 PM",
    "No pets allowed",
    "Keep shared areas clean",
    "No overnight guests without notice"
)

private fun captureLastKnownLocation(
    context: Context,
    area: String
): Triple<Double, Double, String>? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val location = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }
        .maxByOrNull { it.time }
        ?: return null
    val coordinates = String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)
    val label = listOfNotNull(coordinates, area.takeIf { it.isNotBlank() })
        .joinToString(" • ")
    return Triple(location.latitude, location.longitude, label)
}

@Composable
fun AddPropertyScreen(
    viewModel: AddPropertyViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState = uiState.formState

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            uiState.createdPropertyId?.let(onSuccess)
        }
    }

    BackHandler(enabled = formState.currentStep > 1) {
        viewModel.previousStep()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            OwnerTopAppBar(
                title = "Add Property",
                subtitle = null,
                showBackButton = true,
                onBackClick = {
                    if (formState.currentStep > 1) viewModel.previousStep() else onNavigateBack()
                },
                onProfileClick = onNavigateToProfile
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakanakColors.BackgroundMain)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SakanakDimens.ScreenPaddingHorizontal, vertical = SakanakDimens.SpaceMD)
        ) {
            StepProgressHeader(
                currentStep = formState.currentStep,
                onStepClick = viewModel::goToStep
            )

            Spacer(modifier = Modifier.height(SakanakDimens.SpaceMD))

            when (formState.currentStep) {
                1 -> Step1BasicInfo(formState = formState, viewModel = viewModel)
                2 -> Step2Location(formState = formState, viewModel = viewModel)
                3 -> Step3RoomsAndCapacity(formState = formState, viewModel = viewModel)
                4 -> Step4Amenities(formState = formState, viewModel = viewModel)
                5 -> Step5HouseRules(formState = formState, viewModel = viewModel)
                6 -> Step6PhotosAndReview(formState = formState, viewModel = viewModel)
            }

            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(SakanakDimens.SpaceSM))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SakanakColors.ErrorLight, RoundedCornerShape(12.dp))
                        .border(SakanakDimens.BorderWidth, SakanakColors.Error.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SakanakColors.Error,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (formState.currentStep == 1) {
                SakanakButton(
                    text = "Next: Location",
                    showArrow = true,
                    onClick = viewModel::nextStep
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SakanakSecondaryButton(
                        text = "Back",
                        showBackArrow = true,
                        onClick = viewModel::previousStep,
                        modifier = Modifier.weight(1f)
                    )
                    if (formState.currentStep < AddPropertyViewModel.TOTAL_STEPS) {
                        SakanakButton(
                            text = "Next",
                            showArrow = true,
                            onClick = viewModel::nextStep,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        val context = LocalContext.current
                        SakanakButton(
                            text = if (uiState.isSubmitting) "Publishing..." else "Publish",
                            showArrow = false,
                            enabled = !uiState.isSubmitting,
                            onClick = { viewModel.submitProperty(context) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SakanakDimens.SpaceMD))
        }
    }
}

@Composable
private fun StepProgressHeader(
    currentStep: Int,
    onStepClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step $currentStep of ${AddPropertyViewModel.TOTAL_STEPS}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SakanakColors.TextPrimary,
                        fontSize = 14.sp
                    )
                )
                Text(
                    text = stepTitles[currentStep - 1],
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SakanakColors.Secondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stepTitles.forEachIndexed { index, title ->
                    val stepNumber = index + 1
                    val isCurrent = stepNumber == currentStep
                    val isCompleted = stepNumber < currentStep
                    val bgColor = when {
                        isCurrent -> SakanakColors.PrimaryDark
                        isCompleted -> SakanakColors.SecondaryLight
                        else -> SakanakColors.SurfaceSecondary
                    }
                    val textColor = when {
                        isCurrent -> Color.White
                        isCompleted -> SakanakColors.Secondary
                        else -> SakanakColors.TextMuted
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(bgColor)
                            .clickable(enabled = isCompleted) { onStepClick(stepNumber) }
                            .padding(vertical = 6.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent) Color.White else textColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$stepNumber",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) SakanakColors.PrimaryDark else Color.White,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step1BasicInfo(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            StepSectionHeader(
                title = "Basic Info",
                stepBadge = "Step 1",
                icon = Icons.Filled.HomeWork
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Property Title",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = SakanakColors.TextPrimary
                    )
                )
                Text(
                    text = "${formState.title.length} / 60",
                    style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextMuted)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = formState.title,
                onValueChange = viewModel::updateTitle,
                placeholder = {
                    Text(
                        text = "e.g., Sunny 2BR Student Flat near Cairo Univ",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SakanakColors.TextMuted)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                        contentDescription = null,
                        tint = SakanakColors.TextMuted
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    unfocusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    focusedBorderColor = SakanakColors.Primary,
                    unfocusedBorderColor = SakanakColors.Border
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Property Description (وصف الشقة)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = SakanakColors.TextPrimary
                    )
                )
                Text(
                    text = "${formState.description.length} / 500",
                    style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextMuted)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = formState.description,
                onValueChange = viewModel::updateDescription,
                placeholder = {
                    Text(
                        text = "e.g., Quiet 2-bedroom student flat with balcony, high-speed Wi-Fi, and 5-min walk to Cairo University campus.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SakanakColors.TextMuted)
                    )
                },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    unfocusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    focusedBorderColor = SakanakColors.Primary,
                    unfocusedBorderColor = SakanakColors.Border
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Property Type",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PropertyTypeCard(
                    title = "Apartment",
                    subtitle = "Entire unit",
                    icon = Icons.Filled.Apartment,
                    isSelected = formState.propertyType == "Apartment",
                    onClick = { viewModel.updatePropertyType("Apartment") },
                    modifier = Modifier.weight(1f)
                )
                PropertyTypeCard(
                    title = "Shared Room",
                    subtitle = "Single bed space",
                    icon = Icons.Filled.Bed,
                    isSelected = formState.propertyType == "Shared Room",
                    onClick = { viewModel.updatePropertyType("Shared Room") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Monthly Price (EGP)",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = formState.monthlyPriceEgp,
                onValueChange = viewModel::updatePrice,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = SakanakColors.Primary
                    )
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .background(SakanakColors.Surface, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "EGP / mo",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextSecondary
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    unfocusedContainerColor = SakanakColors.PrimaryLight.copy(alpha = 0.3f),
                    focusedBorderColor = SakanakColors.Primary,
                    unfocusedBorderColor = SakanakColors.Border
                )
            )
        }
    }
}

@Composable
private fun Step2Location(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    val context = LocalContext.current
    var isGpsActive by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        isGpsActive = gpsEnabled
        viewModel.setLocationServicesEnabled(gpsEnabled)
        if (isGranted) {
            captureLastKnownLocation(context, formState.areaDistrict)?.let { captured ->
                viewModel.updateLiveLocation(captured.first, captured.second, captured.third)
            }
        }
    }

    LaunchedEffect(Unit) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        isGpsActive = gpsEnabled
        viewModel.setLocationServicesEnabled(gpsEnabled)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            StepSectionHeader(
                title = "Location & GPS",
                stepBadge = "Step 2",
                icon = Icons.Filled.LocationOn
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Live Location Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SakanakColors.Primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live Location (GPS)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            )
                        }

                        if (formState.liveLocationAddress != null) {
                            SakanakBadge(
                                text = "Captured ✓",
                                containerColor = SakanakColors.SecondaryLight,
                                contentColor = SakanakColors.Secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!isGpsActive) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SakanakColors.ErrorLight, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "⚠️ Location (GPS) service is turned OFF on your device. Please turn on Location in system settings to ensure accurate live location.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SakanakColors.Error,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (formState.liveLocationAddress != null) {
                        Text(
                            text = "Location: ${formState.liveLocationAddress}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedButton(
                        onClick = {
                            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.ACCESS_FINE_LOCATION
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED || androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                                val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                                        locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
                                isGpsActive = gpsEnabled
                                viewModel.setLocationServicesEnabled(gpsEnabled)
                                if (gpsEnabled) {
                                    captureLastKnownLocation(context, formState.areaDistrict)?.let { captured ->
                                        viewModel.updateLiveLocation(captured.first, captured.second, captured.third)
                                    }
                                }
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (formState.liveLocationAddress != null) "Update Live Location (GPS)" else "Capture Live Location (تحديد الموقع الحالي)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "University Proximity",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = formState.universityProximity,
                onValueChange = viewModel::updateUniversity,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.School, contentDescription = null, tint = SakanakColors.Primary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Cairo University", "Ain Shams", "AUC", "GUC").forEach { uni ->
                    val isSelected = formState.universityProximity.contains(uni, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) SakanakColors.PrimaryLight else SakanakColors.SurfaceSecondary)
                            .clickable { viewModel.updateUniversity("$uni (5 min walk)") }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = uni,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) SakanakColors.Primary else SakanakColors.TextSecondary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Area / District",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = formState.areaDistrict,
                onValueChange = viewModel::updateArea,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Map, contentDescription = null, tint = SakanakColors.Primary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Street Address",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = formState.address,
                onValueChange = viewModel::updateAddress,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = SakanakColors.Primary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = SakanakComponentShapes.InputField
            )
        }
    }
}

@Composable
private fun Step3RoomsAndCapacity(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            StepSectionHeader(
                title = "Rooms & Capacity",
                stepBadge = "Step 3",
                icon = Icons.Filled.Bed
            )

            Spacer(modifier = Modifier.height(16.dp))

            CounterRow(
                label = "Bedrooms",
                subtitle = "Number of sleeping rooms",
                count = formState.bedroomsCount,
                icon = Icons.Filled.DoorFront,
                onDecrement = { viewModel.updateBedroomsCount(formState.bedroomsCount - 1) },
                onIncrement = { viewModel.updateBedroomsCount(formState.bedroomsCount + 1) }
            )

            HorizontalDivider(color = SakanakColors.Divider, modifier = Modifier.padding(vertical = 12.dp))

            CounterRow(
                label = "Total Beds",
                subtitle = "Beds available for booking",
                count = formState.totalBedsCount,
                icon = Icons.Filled.Bed,
                onDecrement = { viewModel.updateTotalBedsCount(formState.totalBedsCount - 1) },
                onIncrement = { viewModel.updateTotalBedsCount(formState.totalBedsCount + 1) }
            )

            HorizontalDivider(color = SakanakColors.Divider, modifier = Modifier.padding(vertical = 12.dp))

            CounterRow(
                label = "Bathrooms",
                subtitle = "Shared or private bathrooms",
                count = formState.bathroomsCount,
                icon = Icons.Filled.Bathtub,
                onDecrement = { viewModel.updateBathroomsCount(formState.bathroomsCount - 1) },
                onIncrement = { viewModel.updateBathroomsCount(formState.bathroomsCount + 1) }
            )

            HorizontalDivider(color = SakanakColors.Divider, modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Furnished Property",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "Includes beds, desks, and essential furniture",
                        style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
                    )
                }
                Switch(
                    checked = formState.isFurnished,
                    onCheckedChange = { viewModel.toggleFurnished() },
                    colors = SwitchDefaults.colors(checkedTrackColor = SakanakColors.Primary)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step4Amenities(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            StepSectionHeader(
                title = "Amenities",
                stepBadge = "Step 4",
                icon = Icons.Filled.CheckCircle
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Select all amenities available at this property.",
                style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                availableAmenities.forEach { amenity ->
                    val isSelected = formState.amenities.contains(amenity)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) SakanakColors.PrimaryDark else SakanakColors.SurfaceSecondary)
                            .clickable { viewModel.toggleAmenity(amenity) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = amenity,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isSelected) Color.White else SakanakColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step5HouseRules(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    var customRule by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
        shape = SakanakComponentShapes.Card,
        colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
    ) {
        Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
            StepSectionHeader(
                title = "House Rules",
                stepBadge = "Step 5",
                icon = Icons.AutoMirrored.Filled.Rule
            )

            Spacer(modifier = Modifier.height(12.dp))

            commonHouseRules.forEach { rule ->
                val isSelected = formState.houseRules.contains(rule)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) SakanakColors.PrimaryLight else SakanakColors.SurfaceSecondary)
                        .clickable { viewModel.toggleHouseRule(rule) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected) SakanakColors.Primary else SakanakColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SakanakColors.TextPrimary,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customRule,
                    onValueChange = { customRule = it },
                    placeholder = { Text("Add a custom rule...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = SakanakComponentShapes.InputField
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        viewModel.addCustomHouseRule(customRule)
                        customRule = ""
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(SakanakColors.PrimaryDark, RoundedCornerShape(12.dp))
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Rule", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun Step6PhotosAndReview(
    formState: AddPropertyFormState,
    viewModel: AddPropertyViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(SakanakDimens.SpaceMD)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
            shape = SakanakComponentShapes.Card,
            colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
        ) {
            Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
                StepSectionHeader(
                    title = "Photos",
                    stepBadge = "Step 6",
                    icon = Icons.Filled.PhotoLibrary
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select or upload property photos to showcase on your listing.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
                )
                Spacer(modifier = Modifier.height(12.dp))

                val photoPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetMultipleContents()
                ) { uris: List<Uri> ->
                    if (uris.isNotEmpty()) {
                        viewModel.addUploadedPhotos(uris.map { it.toString() })
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Upload Custom Photo Card
                    Card(
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SakanakColors.PrimaryLight)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Upload Photo",
                                tint = SakanakColors.Primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Upload",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SakanakColors.Primary
                                )
                            )
                        }
                    }

                    // Uploaded photos
                    if (formState.imageUrls.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .height(100.dp)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No photos added yet. Tap 'Upload' to select photos.",
                                style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextMuted)
                            )
                        }
                    } else {
                        formState.imageUrls.distinct().forEachIndexed { index, url ->
                            val isSelected = formState.imageUrls.contains(url)
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) SakanakColors.Primary else SakanakColors.Border,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.toggleImageUrl(url) }
                            ) {
                                AsyncImage(
                                    model = Constants.buildImageUrl(url),
                                    contentDescription = "Property Photo ${index + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .background(SakanakColors.PrimaryDark, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Card),
            shape = SakanakComponentShapes.Card,
            colors = CardDefaults.cardColors(containerColor = SakanakColors.Surface)
        ) {
            Column(modifier = Modifier.padding(SakanakDimens.CardPadding)) {
                Text(
                    text = "Listing Summary",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                SummaryRow("Title", formState.title)
                if (formState.description.isNotBlank()) {
                    SummaryRow("Description", formState.description)
                }
                SummaryRow("Type", formState.propertyType)
                SummaryRow("Price", "${formState.monthlyPriceEgp} EGP / month")
                SummaryRow("Location", "${formState.areaDistrict} • ${formState.address}")
                SummaryRow("Near", formState.universityProximity)
                SummaryRow(
                    "Layout",
                    "${formState.bedroomsCount} Bedrooms • ${formState.totalBedsCount} Beds • ${formState.bathroomsCount} Bath"
                )
                SummaryRow("Amenities", formState.amenities.joinToString(", "))
                SummaryRow("Rules", "${formState.houseRules.size} rules configured")
            }
        }
    }
}

@Composable
private fun StepSectionHeader(
    title: String,
    stepBadge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(SakanakColors.PrimaryLight, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SakanakColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 18.sp
                )
            )
        }

        SakanakBadge(
            text = stepBadge,
            containerColor = SakanakColors.SecondaryLight,
            contentColor = SakanakColors.Secondary
        )
    }
}

@Composable
private fun PropertyTypeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SakanakColors.PrimaryDark else SakanakColors.PrimaryLight.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Color.White else SakanakColors.PrimaryDark
                )
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else SakanakColors.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else SakanakColors.TextPrimary
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else SakanakColors.TextSecondary
                )
            )
        }
    }
}

@Composable
private fun CounterRow(
    label: String,
    subtitle: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SakanakColors.Primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(36.dp)
                    .background(SakanakColors.SurfaceSecondary, CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(36.dp)
                    .background(SakanakColors.PrimaryLight, CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Increase $label", tint = SakanakColors.Primary)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = SakanakColors.TextSecondary)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = SakanakColors.TextPrimary
            )
        )
    }
}
