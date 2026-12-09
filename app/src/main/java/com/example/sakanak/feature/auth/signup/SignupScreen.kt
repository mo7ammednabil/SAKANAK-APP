package com.example.sakanak.feature.auth.signup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.ui.components.SakanakButton
import com.example.sakanak.ui.components.SakanakLogoHeader
import com.example.sakanak.ui.components.SakanakTextField
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakComponentShapes
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun SignupScreen(
    viewModel: SignupViewModel,
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: (email: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onProfileImageSelected(uri)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakanakColors.BackgroundMain)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        SakanakLogoHeader(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Create your account",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SakanakColors.TextPrimary,
                fontSize = 26.sp
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Join SAKANAK as a Student or Property Owner.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Role Selection Section
        Text(
            text = "Account Type",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = SakanakColors.TextPrimary,
                fontSize = 13.sp
            ),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isStudentSelected = uiState.selectedRole == UserRole.STUDENT
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.onRoleSelect(UserRole.STUDENT) }
                    .border(
                        width = if (isStudentSelected) 1.5.dp else 1.dp,
                        color = if (isStudentSelected) SakanakColors.Primary else SakanakColors.Border,
                        shape = RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isStudentSelected) SakanakColors.PrimaryLight else Color.White
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isStudentSelected) SakanakColors.Primary else SakanakColors.PrimaryLight,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.School,
                            contentDescription = null,
                            tint = if (isStudentSelected) Color.White else SakanakColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "Find housing",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }

                    if (isStudentSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = SakanakColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            val isOwnerSelected = uiState.selectedRole == UserRole.PROPERTY_OWNER
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.onRoleSelect(UserRole.PROPERTY_OWNER) }
                    .border(
                        width = if (isOwnerSelected) 1.5.dp else 1.dp,
                        color = if (isOwnerSelected) SakanakColors.Secondary else SakanakColors.Border,
                        shape = RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOwnerSelected) SakanakColors.SecondaryLight else Color.White
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isOwnerSelected) SakanakColors.Secondary else SakanakColors.SecondaryLight,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HomeWork,
                            contentDescription = null,
                            tint = if (isOwnerSelected) Color.White else SakanakColors.Secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Owner",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SakanakColors.TextPrimary,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = "List properties",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SakanakColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }

                    if (isOwnerSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = SakanakColors.Secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile Picture Picker (Optional)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(SakanakColors.PrimaryLight)
                    .border(2.dp, SakanakColors.Primary, CircleShape)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.profileImageUri != null) {
                    AsyncImage(
                        model = uiState.profileImageUri,
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Default Profile Picture",
                        tint = SakanakColors.Primary,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(SakanakColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddAPhoto,
                        contentDescription = "Select Photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (uiState.profileImageUri != null) "Change Photo (Optional)" else "Profile Photo (Optional)",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Common Fields
        SakanakTextField(
            value = uiState.fullName,
            onValueChange = viewModel::onFullNameChange,
            label = "Full Name",
            placeholder = "e.g. Omar Hassan",
            leadingIcon = Icons.Outlined.Person,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            label = "Email Address",
            placeholder = "student@university.edu.eg",
            leadingIcon = Icons.Outlined.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.phone,
            onValueChange = viewModel::onPhoneChange,
            label = "Phone Number",
            placeholder = "01012345678",
            leadingIcon = Icons.Outlined.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.city,
            onValueChange = viewModel::onCityChange,
            label = "City / المحافظة",
            placeholder = "e.g. Cairo or Giza",
            leadingIcon = Icons.Outlined.LocationOn,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Role-Specific Fields
        if (uiState.selectedRole == UserRole.STUDENT) {
            SakanakTextField(
                value = uiState.university,
                onValueChange = viewModel::onUniversityChange,
                label = "University / الجامعة",
                placeholder = "e.g. Cairo University",
                leadingIcon = Icons.Outlined.School,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SakanakTextField(
                value = uiState.faculty,
                onValueChange = viewModel::onFacultyChange,
                label = "Faculty / College / الكلية",
                placeholder = "e.g. Faculty of Engineering",
                leadingIcon = Icons.Outlined.AccountBalance,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(16.dp))
        } else {
            SakanakTextField(
                value = uiState.district,
                onValueChange = viewModel::onDistrictChange,
                label = "District / Area / المنطقة",
                placeholder = "e.g. Dokki, Nasr City, Smouha",
                leadingIcon = Icons.Outlined.Map,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Gender Selector
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Gender",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = SakanakColors.TextPrimary,
                    fontSize = 13.sp
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isMaleSelected = uiState.gender == Gender.MALE
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(SakanakDimens.InputHeight)
                        .clickable { viewModel.onGenderChange(Gender.MALE) }
                        .border(
                            width = if (isMaleSelected) 1.5.dp else 1.dp,
                            color = if (isMaleSelected) SakanakColors.Primary else SakanakColors.Border,
                            shape = SakanakComponentShapes.InputField
                        ),
                    shape = SakanakComponentShapes.InputField,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMaleSelected) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Male,
                            contentDescription = null,
                            tint = if (isMaleSelected) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Male",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isMaleSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isMaleSelected) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }

                val isFemaleSelected = uiState.gender == Gender.FEMALE
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(SakanakDimens.InputHeight)
                        .clickable { viewModel.onGenderChange(Gender.FEMALE) }
                        .border(
                            width = if (isFemaleSelected) 1.5.dp else 1.dp,
                            color = if (isFemaleSelected) SakanakColors.Primary else SakanakColors.Border,
                            shape = SakanakComponentShapes.InputField
                        ),
                    shape = SakanakComponentShapes.InputField,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFemaleSelected) SakanakColors.PrimaryLight else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Female,
                            contentDescription = null,
                            tint = if (isFemaleSelected) SakanakColors.Primary else SakanakColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Female",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isFemaleSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isFemaleSelected) SakanakColors.Primary else SakanakColors.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Password",
            placeholder = "At least 8 characters",
            leadingIcon = Icons.Outlined.Lock,
            trailingIcon = if (uiState.isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
            onTrailingIconClick = viewModel::togglePasswordVisibility,
            isPassword = true,
            isPasswordVisible = uiState.isPasswordVisible,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(16.dp))

        SakanakTextField(
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = "Confirm Password",
            placeholder = "Repeat your password",
            leadingIcon = Icons.Outlined.Lock,
            trailingIcon = if (uiState.isConfirmPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
            onTrailingIconClick = viewModel::toggleConfirmPasswordVisibility,
            isPassword = true,
            isPasswordVisible = uiState.isConfirmPasswordVisible,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        uiState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SakanakColors.Error,
                    fontSize = 12.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SakanakButton(
            text = "Continue",
            showArrow = true,
            isLoading = uiState.isLoading,
            onClick = { viewModel.signup(onSignupSuccess) }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SakanakColors.TextSecondary,
                    fontSize = 14.sp
                )
            )
            Text(
                text = "Log In",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SakanakColors.Primary,
                    fontSize = 14.sp
                ),
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
