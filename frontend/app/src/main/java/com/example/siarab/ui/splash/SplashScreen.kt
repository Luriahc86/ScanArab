package com.example.siarab.ui.splash

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.siarab.R
import com.example.siarab.ui.components.drawSparkle
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.CoralPop
import com.example.siarab.ui.theme.DarkScanArabColors
import com.example.siarab.ui.theme.Grape
import com.example.siarab.ui.theme.LeafGreen
import com.example.siarab.ui.theme.LightScanArabColors
import com.example.siarab.ui.theme.NightInk
import com.example.siarab.ui.theme.SkyBlue
import com.example.siarab.ui.theme.SunnyYellow
import com.example.siarab.ui.theme.SunnyYellowDeep
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Geometri sama dengan res/drawable/ic_scanarab_mark.xml (viewport 100)
private val BracketPaths = listOf(
    CoralPop to "M22,37 L22,28 Q22,22 28,22 L37,22",
    SkyBlue to "M63,22 L72,22 Q78,22 78,28 L78,37",
    LeafGreen to "M22,63 L22,72 Q22,78 28,78 L37,78",
    Grape to "M78,63 L78,72 Q78,78 72,78 L63,78"
)
// Arah terbang masuk tiap bracket (dari luar sudut)
private val BracketFrom = listOf(
    Offset(-1f, -1f), Offset(1f, -1f), Offset(-1f, 1f), Offset(1f, 1f)
)
private const val GlyphTop =
    "M60.5,31.5 C53,27 42,30.5 42.5,38.5 C43,44.5 48,47.5 55,47.5"
private const val GlyphBottom =
    "M55,47.5 C44,47.5 37.5,53.5 38.5,60.5 C39.5,68.5 47.5,72.5 56.5,71.5 C60.5,71 63.5,69.5 65.5,67.5"

private fun parse(d: String): Path = PathParser().parsePathString(d).toPath()

/**
 * Splash animasi: logo "dirakit" satu per satu, lalu wordmark
 * melompat masuk. Dipanggil setelah splash sistem Android.
 */
@Composable
fun SplashScreen(
    darkTheme: Boolean,
    onFinished: () -> Unit
) {
    val colors = if (darkTheme) DarkScanArabColors else LightScanArabColors
    val finish by rememberUpdatedState(onFinished)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(context, lifecycleOwner) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        // Use the media volume; avoid interrupting music already being played.
        val player = if (audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0 && !audio.isMusicActive) {
            val candidate = MediaPlayer()
            try {
                candidate.setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build())
                context.resources.openRawResourceFd(R.raw.splash_melody).use { file ->
                    candidate.setDataSource(file.fileDescriptor, file.startOffset, file.length)
                }
                candidate.prepare()
                candidate.setVolume(0.45f, 0.45f)
                candidate.start()
                candidate
            } catch (_: Exception) {
                candidate.release()
                null
            }
        } else null
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) runCatching { player?.pause() }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player?.release()
        }
    }

    val tile = remember { Animatable(0f) }
    val brackets = remember { List(4) { Animatable(0f) } }
    val glyph = remember { Animatable(0f) }
    val scanLine = remember { Animatable(0f) }
    val scanY = remember { Animatable(30f) }
    val letters = remember { List(4) { Animatable(0f) } }
    val pill = remember { Animatable(0f) }
    val tagline = remember { Animatable(0f) }
    val confetti = remember { Animatable(0f) }
    val exit = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            // 1. Kotak kuning memantul masuk
            launch {
                tile.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f))
            }
            launch {
                delay(150)
                confetti.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 120f))
            }
            // 2. Bracket terbang dari sudut, bergantian
            brackets.forEachIndexed { i, anim ->
                launch {
                    delay(320L + i * 90L)
                    anim.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
                }
            }
            // 3. Huruf ع ditulis
            launch {
                delay(620)
                glyph.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
            }
            // 4. Garis scan muncul lalu menyapu ke atas-bawah
            launch {
                delay(1100)
                launch { scanLine.animateTo(1f, tween(180)) }
                scanY.animateTo(
                    targetValue = 50f,
                    animationSpec = keyframes {
                        durationMillis = 800
                        30f at 0
                        72f at 380 using FastOutSlowInEasing
                        50f at 800 using FastOutSlowInEasing
                    }
                )
            }
            // 5. Huruf "scan" melompat satu per satu
            letters.forEachIndexed { i, anim ->
                launch {
                    delay(1250L + i * 80L)
                    anim.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 400f))
                }
            }
            // 6. Pil "arab" berayun masuk
            launch {
                delay(1600)
                pill.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 260f))
            }
            launch {
                delay(1900)
                tagline.animateTo(1f, tween(400))
            }
        }
        delay(550)
        exit.animateTo(1f, tween(260, easing = LinearEasing))
        finish()
    }

    // Titik-titik confetti mengambang pelan
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    val bracketPaths = remember { BracketPaths.map { it.first to parse(it.second) } }
    val glyphTop = remember { parse(GlyphTop) }
    val glyphBottom = remember { parse(GlyphBottom) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .graphicsLayer { alpha = 1f - exit.value },
        contentAlignment = Alignment.Center
    ) {

        SplashConfetti(
            modifier = Modifier.matchParentSize(),
            progress = confetti.value,
            float = float
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // ------------------------------------------------
            // LOGO MARK
            // ------------------------------------------------
            Canvas(modifier = Modifier.size(148.dp)) {
                val u = size.width / 100f

                withTransform({
                    scale(u, u, pivot = Offset.Zero)
                }) {
                    // Kotak memantul dari kecil + sedikit berputar
                    val t = tile.value
                    withTransform({
                        scale(t, t, pivot = Offset(50f, 50f))
                        rotate((1f - t) * -18f, pivot = Offset(50f, 50f))
                    }) {
                        drawRoundRect(
                            color = SunnyYellowDeep,
                            topLeft = Offset(8f, 12f),
                            size = Size(84f, 80f),
                            cornerRadius = CornerRadius(22f)
                        )
                        drawRoundRect(
                            color = SunnyYellow,
                            topLeft = Offset(8f, 8f),
                            size = Size(84f, 80f),
                            cornerRadius = CornerRadius(22f)
                        )
                    }

                    withTransform({ translate(0f, -2f) }) {

                        bracketPaths.forEachIndexed { i, (color, path) ->
                            val p = brackets[i].value
                            if (p <= 0f) return@forEachIndexed
                            val from = BracketFrom[i] * (1f - p) * 26f
                            withTransform({ translate(from.x, from.y) }) {
                                drawPath(
                                    path = path,
                                    color = color.copy(alpha = p.coerceIn(0f, 1f)),
                                    style = Stroke(width = 6f, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                                )
                            }
                        }

                        // ع digambar seperti ditulis: busur atas lalu bawah
                        val g = glyph.value
                        drawTrimmed(glyphTop, (g / 0.4f).coerceIn(0f, 1f))
                        drawTrimmed(glyphBottom, ((g - 0.4f) / 0.6f).coerceIn(0f, 1f))

                        // Garis scan
                        val a = scanLine.value
                        if (a > 0f) {
                            val y = scanY.value
                            drawRoundRect(
                                color = Color.White.copy(alpha = a),
                                topLeft = Offset(26f, y - 4.5f),
                                size = Size(48f, 9f),
                                cornerRadius = CornerRadius(4.5f)
                            )
                            drawRoundRect(
                                color = CoralPop.copy(alpha = a),
                                topLeft = Offset(28f, y - 2.5f),
                                size = Size(44f, 5f),
                                cornerRadius = CornerRadius(2.5f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ------------------------------------------------
            // WORDMARK
            // ------------------------------------------------
            val wordStyle = TextStyle(
                fontFamily = Baloo2,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
                lineHeight = 44.sp
            )
            val letterColors = listOf(CoralPop, SkyBlue, LeafGreen, Grape)

            Row(verticalAlignment = Alignment.CenterVertically) {

                "scan".forEachIndexed { i, c ->
                    val p = letters[i].value
                    Text(
                        text = c.toString(),
                        style = wordStyle.copy(
                            color = letterColors[i],
                            shadow = Shadow(
                                color = NightInk.copy(alpha = 0.14f),
                                offset = Offset(0f, 5f)
                            )
                        ),
                        modifier = Modifier.graphicsLayer {
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * 60.dp.toPx()
                            scaleX = 0.6f + 0.4f * p
                            scaleY = 0.6f + 0.4f * p
                        }
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val q = pill.value
                Box(
                    modifier = Modifier.graphicsLayer {
                        alpha = q.coerceIn(0f, 1f)
                        rotationZ = -3f + (1f - q) * -28f
                        scaleX = 0.4f + 0.6f * q
                        scaleY = 0.4f + 0.6f * q
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = 5.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CoralPop)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            // dark mode: pil kuning agar tidak tenggelam di latar gelap
                            .background(if (darkTheme) SunnyYellow else NightInk)
                            .padding(horizontal = 15.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "arab",
                            style = wordStyle.copy(
                                color = if (darkTheme) NightInk else SunnyYellow
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Yuk, scan & belajar bahasa Arab!",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.graphicsLayer {
                    alpha = tagline.value
                    translationY = (1f - tagline.value) * 12.dp.toPx()
                }
            )
        }
    }
}

private fun DrawScope.drawTrimmed(path: Path, fraction: Float) {
    if (fraction <= 0f) return
    val measure = PathMeasure().apply { setPath(path, false) }
    val segment = Path()
    measure.getSegment(0f, measure.length * fraction, segment, true)
    drawPath(
        path = segment,
        color = NightInk,
        style = Stroke(width = 8.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}


// =============================================================
// CONFETTI
// =============================================================

private data class Bit(
    val x: Float,
    val y: Float,
    val r: Float,
    val color: Color,
    val kind: Int, // 0 titik, 1 cincin, 2 bintang
    val delay: Float
)

private val Bits = listOf(
    Bit(0.14f, 0.16f, 0.022f, CoralPop, 0, 0.00f),
    Bit(0.50f, 0.10f, 0.012f, SunnyYellow, 0, 0.10f),
    Bit(0.86f, 0.18f, 0.014f, SkyBlue, 0, 0.20f),
    Bit(0.10f, 0.46f, 0.030f, SkyBlue, 1, 0.15f),
    Bit(0.88f, 0.78f, 0.034f, LeafGreen, 1, 0.25f),
    Bit(0.16f, 0.80f, 0.018f, Grape, 0, 0.30f),
    Bit(0.78f, 0.90f, 0.012f, CoralPop, 0, 0.35f),
    Bit(0.74f, 0.28f, 0.045f, SkyBlue, 2, 0.05f),
    Bit(0.10f, 0.66f, 0.028f, CoralPop, 2, 0.40f),
    Bit(0.90f, 0.50f, 0.012f, SunnyYellow, 0, 0.45f)
)

@Composable
private fun SplashConfetti(
    modifier: Modifier,
    progress: Float,
    float: Float
) {
    Canvas(modifier = modifier) {
        val unit = minOf(size.width, size.height)
        Bits.forEachIndexed { i, b ->
            // tiap bit muncul sedikit bergiliran
            val p = ((progress - b.delay) / (1f - b.delay)).coerceIn(0f, 1.2f)
            if (p <= 0f) return@forEachIndexed
            val bob = float * unit * 0.008f * (if (i % 2 == 0) 1f else -1f)
            val center = Offset(size.width * b.x, size.height * b.y + bob)
            val radius = unit * b.r * p
            when (b.kind) {
                0 -> drawCircle(b.color, radius, center)
                1 -> drawCircle(b.color, radius, center, style = Stroke(unit * 0.014f))
                else -> drawSparkle(center, radius, b.color)
            }
        }
    }
}
