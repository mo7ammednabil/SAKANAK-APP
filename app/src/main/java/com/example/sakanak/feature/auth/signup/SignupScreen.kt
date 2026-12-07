package com.example.sakanak.feature.auth.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Female
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sakanak.ui.components.SakanakBadge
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
    onSignupSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
            text = "Join verified students and find your safe home near campus.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SakanakColors.TextSecondary,
                fontSize = 14.sp
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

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
