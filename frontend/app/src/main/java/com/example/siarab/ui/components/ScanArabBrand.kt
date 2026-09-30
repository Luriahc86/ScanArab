package com.example.siarab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.R
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.CoralPop
import com.example.siarab.ui.theme.Grape
import com.example.siarab.ui.theme.LeafGreen
import com.example.siarab.ui.theme.NightInk
import com.example.siarab.ui.theme.SkyBlue
import com.example.siarab.ui.theme.SunnyYellow

// =============================================================
// LOGO MARK
// =============================================================

@Composable
fun ScanArabMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Image(
        painter = painterResource(R.drawable.ic_scanarab_mark),
        contentDescription = "Logo ScanArab",
        modifier = modifier.size(size)
    )
}


// =============================================================
// WORDMARK  "scan [arab]"
// =============================================================

/**
 * @param onDark true bila diletakkan di atas latar gelap/berwarna
 * (misal header biru). Huruf "scan" menjadi putih dan pil "arab"
 * menjadi kuning, mengikuti varian biru di brand guide.
 */
@Composable
fun ScanArabWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 32.sp,
    onDark: Boolean = false
) {
    val scanColors =
        if (onDark) List(4) { Color.White }
        else listOf(CoralPop, SkyBlue, LeafGreen, Grape)

    val shadowColor =
        if (onDark) NightInk.copy(alpha = 0.28f)
        else NightInk.copy(alpha = 0.14f)

    val pillColor = if (onDark) SunnyYellow else NightInk
    val pillText = if (onDark) NightInk else SunnyYellow

    val style = TextStyle(
        fontFamily = Baloo2,
        fontWeight = FontWeight.ExtraBold,
        fontSize = fontSize,
        lineHeight = fontSize,
        shadow = Shadow(
            color = shadowColor,
            offset = Offset(0f, fontSize.value * 0.12f),
            blurRadius = 0f
        )
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {

        "scan".forEachIndexed { index, char ->
            Text(
                text = char.toString(),
                style = style.copy(color = scanColors[index])
            )
        }

        Spacer(modifier = Modifier.width((fontSize.value * 0.3f).dp))

        Box(
            modifier = Modifier.rotate(-3f)
        ) {
            // Bayangan coral di bawah pil
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = (fontSize.value * 0.12f).dp)
                    .clip(RoundedCornerShape((fontSize.value * 0.38f).dp))
                    .background(CoralPop)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape((fontSize.value * 0.38f).dp))
                    .background(pillColor)
                    .padding(
                        horizontal = (fontSize.value * 0.34f).dp,
                        vertical = (fontSize.value * 0.04f).dp
                    )
            ) {
                Text(
                    text = "arab",
                    style = style.copy(
                        color = pillText,
                        shadow = null
                    )
                )
            }
        }
    }
}

// =============================================================
// CONFETTI (titik, cincin, dan bintang seperti di brand guide)
// =============================================================

/**
 * Dekorasi latar. Posisi memakai pecahan lebar/tinggi sehingga
 * tetap proporsional di layar kecil maupun tablet.
 */
@Composable
fun BrandConfetti(
    modifier: Modifier = Modifier,
    dotColors: List<Color> = listOf(SunnyYellow, Color.White, CoralPop, Color.White),
    ringColors: List<Color> = listOf(Color.White, SunnyYellow),
    sparkleColor: Color = Color.White,
    // true bila sisi kiri berisi teks (misal kartu hero),
    // dekorasi hanya digambar di separuh kanan.
    rightSideOnly: Boolean = false
) {
    Canvas(modifier = modifier) {
        val unit = minOf(size.width, size.height)

        val dots = listOf(
            Triple(0.10f, 0.18f, 0.030f),
            Triple(0.52f, 0.08f, 0.018f),
            Triple(0.14f, 0.82f, 0.024f),
            Triple(0.90f, 0.22f, 0.022f)
        )
        dots.forEachIndexed { i, (x, y, r) ->
            if (rightSideOnly && x < 0.5f) return@forEachIndexed
            drawCircle(
                color = dotColors[i % dotColors.size],
                radius = unit * r,
                center = Offset(size.width * x, size.height * y)
            )
        }

        val rings = listOf(
            Triple(0.07f, 0.52f, 0.034f),
            Triple(0.92f, 0.78f, 0.040f)
        )
        rings.forEachIndexed { i, (x, y, r) ->
            if (rightSideOnly && x < 0.5f) return@forEachIndexed
            drawCircle(
                color = ringColors[i % ringColors.size],
                radius = unit * r,
                center = Offset(size.width * x, size.height * y),
                style = Stroke(width = unit * 0.016f)
            )
        }

        drawSparkle(
            center = Offset(size.width * 0.80f, size.height * 0.14f),
            radius = unit * 0.05f,
            color = sparkleColor
        )
    }
}

/** Bintang empat sudut dengan sisi melengkung ke dalam. */
fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val c = radius * 0.18f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + c, center.y - c, center.x + radius, center.y)
        quadraticTo(center.x + c, center.y + c, center.x, center.y + radius)
        quadraticTo(center.x - c, center.y + c, center.x - radius, center.y)
        quadraticTo(center.x - c, center.y - c, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}


// =============================================================
// TAGLINE
// =============================================================

@Composable
fun ScanArabTagline(
    modifier: Modifier = Modifier,
    color: Color,
    fontSize: TextUnit = 14.sp
) {
    Text(
        text = "Yuk, scan & belajar bahasa Arab!",
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold
    )
}
