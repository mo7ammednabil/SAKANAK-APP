package com.example.sakanak.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sakanak.ui.theme.SakanakColors
import com.example.sakanak.ui.theme.SakanakComponentShapes
import com.example.sakanak.ui.theme.SakanakDimens

@Composable
fun SakanakSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBackArrow: Boolean = false
) {
    val debouncedClick = rememberDebouncedClick(onClick = onClick)

    Button(
        onClick = debouncedClick,
        modifier = modifier
            .height(SakanakDimens.ButtonHeight)
            .border(SakanakDimens.BorderWidth, SakanakColors.Border, SakanakComponentShapes.Button),
        shape = SakanakComponentShapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = SakanakColors.PrimaryDark
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackArrow) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = SakanakColors.PrimaryDark
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SakanakColors.PrimaryDark
                )
            )
        }
    }
}
