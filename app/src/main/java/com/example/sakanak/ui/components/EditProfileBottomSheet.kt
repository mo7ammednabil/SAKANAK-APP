package com.example.sakanak.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.sakanak.R
import com.example.sakanak.ui.theme.SakanakColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    currentName: String,
    currentCity: String,
    currentUniversityOrDistrict: String,
    currentFacultyOrRole: String,
    currentAvatarUrl: String?,
    currentPhone: String,
    thirdFieldLabel: String = "University (الجامعة)",
    thirdFieldPlaceholder: String = "e.g. Cairo University, Ain Shams",
    thirdIcon: ImageVector = Icons.Filled.School,
    fourthFieldLabel: String = "Faculty / College (الكلية)",
    fourthFieldPlaceholder: String = "e.g. Engineering, Medicine",
    fourthIcon: ImageVector = Icons.Filled.Work,
    onSave: (name: String, city: String, thirdValue: String, fourthValue: String, avatarUrl: String?, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SakanakColors.BackgroundMain,
        contentColor = SakanakColors.TextPrimary
    ) {
        EditProfileContent(
            currentName = currentName,
            currentCity = currentCity,
            currentUniversityOrDistrict = currentUniversityOrDistrict,
            currentFacultyOrRole = currentFacultyOrRole,
            currentAvatarUrl = currentAvatarUrl,
            currentPhone = currentPhone,
            thirdFieldLabel = thirdFieldLabel,
            thirdFieldPlaceholder = thirdFieldPlaceholder,
            thirdIcon = thirdIcon,
            fourthFieldLabel = fourthFieldLabel,
            fourthFieldPlaceholder = fourthFieldPlaceholder,
            fourthIcon = fourthIcon,
            onSave = onSave,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun EditProfileContent(
    currentName: String,
    currentCity: String,
    currentUniversityOrDistrict: String,
    currentFacultyOrRole: String,
    currentAvatarUrl: String?,
    currentPhone: String,
    thirdFieldLabel: String,
    thirdFieldPlaceholder: String,
    thirdIcon: ImageVector,
    fourthFieldLabel: String,
    fourthFieldPlaceholder: String,
    fourthIcon: ImageVector,
    onSave: (name: String, city: String, thirdValue: String, fourthValue: String, avatarUrl: String?, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var city by remember { mutableStateOf(currentCity) }
    var thirdValue by remember { mutableStateOf(currentUniversityOrDistrict) }
    var fourthValue by remember { mutableStateOf(currentFacultyOrRole) }
    var phone by remember { mutableStateOf(currentPhone) }
    var avatarUrl by remember { mutableStateOf(currentAvatarUrl) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUrl = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Edit Profile (تعديل الملف الشخصي)",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = SakanakColors.TextPrimary
                )
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = SakanakColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Avatar Image Picker Container
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, SakanakColors.Primary, CircleShape)
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.onboarding1),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Change Photo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(onClick = { photoPickerLauncher.launch("image/*") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = SakanakColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Photo (تغيير الصورة)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = SakanakColors.Primary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Full Name Field
        SakanakTextField(
            value = name,
            onValueChange = { name = it },
            label = "Full Name (الاسم)",
            placeholder = "Enter name",
            leadingIcon = Icons.Filled.Person
        )

        Spacer(modifier = Modifier.height(12.dp))

        // City (المدينة) Field
        SakanakTextField(
            value = city,
            onValueChange = { city = it },
            label = "City (المدينة)",
            placeholder = "e.g. Cairo, Giza, Alexandria",
            leadingIcon = Icons.Filled.LocationOn
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Third Field (University for Student / District for Owner)
        SakanakTextField(
            value = thirdValue,
            onValueChange = { thirdValue = it },
            label = thirdFieldLabel,
            placeholder = thirdFieldPlaceholder,
            leadingIcon = thirdIcon
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Fourth Field (Faculty for Student / Role for Owner)
        SakanakTextField(
            value = fourthValue,
            onValueChange = { fourthValue = it },
            label = fourthFieldLabel,
            placeholder = fourthFieldPlaceholder,
            leadingIcon = fourthIcon
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Phone Number Field
        SakanakTextField(
            value = phone,
            onValueChange = { phone = it },
            label = "Phone Number (رقم الهاتف)",
            placeholder = "01012345678",
            leadingIcon = Icons.Filled.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(24.dp))

        SakanakButton(
            text = "Save Changes (حفظ التغييرات)",
            onClick = {
                onSave(
                    name.ifBlank { currentName },
                    city.ifBlank { currentCity },
                    thirdValue.ifBlank { currentUniversityOrDistrict },
                    fourthValue.ifBlank { currentFacultyOrRole },
                    avatarUrl,
                    phone.ifBlank { currentPhone }
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
