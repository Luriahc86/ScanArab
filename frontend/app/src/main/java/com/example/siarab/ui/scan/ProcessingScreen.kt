package com.example.siarab.ui.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.SiarabDarkBackground
import com.example.siarab.ui.theme.SiarabDarkBorder
import com.example.siarab.ui.theme.SiarabDarkSecondaryText
import com.example.siarab.ui.theme.SiarabDarkSoftTeal
import com.example.siarab.ui.theme.SiarabDarkText
import com.example.siarab.ui.theme.SiarabLightBackground
import com.example.siarab.ui.theme.SiarabLightBorder
import com.example.siarab.ui.theme.SiarabLightSecondaryText
import com.example.siarab.ui.theme.SiarabLightText
import com.example.siarab.ui.theme.SiarabSoftTeal
import com.example.siarab.ui.theme.SiarabTeal

@Composable
fun ProcessingScreen(
    darkTheme: Boolean = false,
    onCancelClick: () -> Unit = {}
) {

    val background =
        if (darkTheme) SiarabDarkBackground else SiarabLightBackground

    val iconBackground =
        if (darkTheme) SiarabDarkSoftTeal else SiarabSoftTeal

    val trackColor =
        if (darkTheme) SiarabDarkBorder else SiarabLightBorder

    val textPrimary =
        if (darkTheme) SiarabDarkText else SiarabLightText

    val textSecondary =
        if (darkTheme) SiarabDarkSecondaryText else SiarabLightSecondaryText

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .navigationBarsPadding()
    ) {

        Text(
            text = "Scan Kosa Kata",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 20.dp),
            color = textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        iconBackground,
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = SiarabTeal,
                    trackColor = trackColor,
                    strokeWidth = 3.dp
                )
            }

            Text(
                text = "Mengenali teks Arab...",
                color = textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Mohon tunggu sebentar",
                color = textSecondary,
                fontSize = 13.sp
            )
        }

        TextButton(
            onClick = onCancelClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Batal",
                color = SiarabTeal,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
