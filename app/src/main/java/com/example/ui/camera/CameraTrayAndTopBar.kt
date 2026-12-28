package com.example.ui.camera

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tonality
import androidx.compose.material.icons.rounded.VideoStable
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.camera.CameraAspectRatio
import com.example.camera.CameraCaptureMode
import com.example.camera.CameraExtensionMode
import com.example.camera.CameraFlashMode
import com.example.camera.CameraPhotoFormat
import com.example.camera.CameraQuickControl
import com.example.camera.CameraResolutionTier
import com.example.camera.CameraSaveMode
import com.example.camera.CameraUiState
import com.example.camera.LivePhotoQuality
import com.example.camera.LivePhotoStatus
import com.example.ui.theme.LocalReduceMotion
import kotlin.math.roundToInt

private val TopActiveBlue = Color(0xFF8FA9FF)
private val LiveGold = Color(0xFFFFD60A)
private val LiveSavedGreen = Color(0xFF34C759)
private val IosSheetGlass = Color(0xEE11141F)
private val IosSheetLite = Color(0xF811141F)
private val IosCardSurface = Color(0x16FFFFFF)

/**
 * Single Unified iOS 27 Top Navigation Bar:
 * - Left: 44.dp Liquid Glass Back circle.
 * - Right: ONE single compact translucent Liquid Glass capsule containing all mode-specific
 *   quick controls + divider + 6-dot (2x3) Settings button at the far right end.
 */
@Composable
fun CameraTopBar(
    state: CameraUiState,
    isIndonesian: Boolean,
    reduceBlur: Boolean,
    onBack: () -> Unit,
    onControlClick: (CameraQuickControl) -> Unit,
    onOpenSettingsTray: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTopControls = remember(state.captureMode) {
        if (state.captureMode == CameraCaptureMode.VIDEO) {
            CameraQuickControl.VIDEO_TOP_BAR
        } else {
            CameraQuickControl.PHOTO_TOP_BAR
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val shouldPulseLive = !reduceMotion &&
        state.isLivePhotoEnabled &&
        state.livePhotoStatus == LivePhotoStatus.ON &&
        state.captureMode != CameraCaptureMode.VIDEO
    val pulseAlpha = if (shouldPulseLive) {
        rememberInfiniteTransition(label = "live_nav_pulse").animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
            label = "live_pulse_alpha"
        ).value
    } else 1.0f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val modeName = when (state.captureMode) {
            CameraCaptureMode.VIDEO -> "VIDEO"
            CameraCaptureMode.PORTRAIT -> if (isIndonesian) "POTRET" else "PORTRAIT"
            else -> if (isIndonesian) "FOTO" else "PHOTO"
        }
        val recordTime = String.format("%02d:%02d", state.recordingDurationSec / 60, state.recordingDurationSec % 60)
        Surface(
            onClick = { if (!state.isRecording) onControlClick(CameraQuickControl.RATIO) },
            shape = CircleShape,
            color = if (state.isRecording) Color(0xD4B3261E) else Color(0xCC141416),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier.testTag("camera_mode_ratio_pill")
        ) {
            Text(
                text = if (state.isRecording) recordTime else "$modeName   ${state.aspectRatio.label}",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }
        if (!state.isRecording) {
            TopNavCapsule(state, isIndonesian, onControlClick, onOpenSettingsTray)
        }
    }
}

/**
 * Kapsul navigasi kanan atas.
 * Video: Flash, Stabilizer, LUT, LOG, Kontrol. Foto/Potret: Malam, Flash, Live, HDR, LUT, Kontrol.
 */
@Composable
private fun TopNavCapsule(
    state: CameraUiState,
    isIndonesian: Boolean,
    onControlClick: (CameraQuickControl) -> Unit,
    onOpenSettingsTray: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color(0xD91A1D24),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Row(modifier = Modifier.padding(horizontal = 6.dp)) {
            val item: @Composable (String, () -> Unit, @Composable () -> Unit) -> Unit = { name, action, content ->
                androidx.compose.foundation.layout.Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 30.dp, height = 32.dp)
                        .clip(CircleShape)
                        .clickable(onClickLabel = name, onClick = action)
                        .testTag("top_nav_$name")
                ) { content() }
            }
            val isVideo = state.captureMode == CameraCaptureMode.VIDEO
            val slash = Modifier.drawWithContent {
                drawContent()
                val from = androidx.compose.ui.geometry.Offset(0f, 0f)
                val to = androidx.compose.ui.geometry.Offset(size.width, size.height)
                drawLine(Color.White, from, to, strokeWidth = 1.8.dp.toPx())
            }
            val boxed: @Composable (String, Boolean, Modifier) -> Unit = { label, active, extra ->
                val tint = if (active) LiveGold else Color.White
                Text(
                    label,
                    color = tint,
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Black,
                    modifier = extra
                        .border(1.5.dp, tint, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
            if (!isVideo) {
                item("Night", { onControlClick(CameraQuickControl.NIGHT_MODE) }) {
                    val night = resolveControlVisual(CameraQuickControl.NIGHT_MODE, state, isIndonesian)
                    Icon(night.icon, "Night", tint = if (night.isActive) LiveGold else Color.White, modifier = Modifier.size(18.dp))
                }
            }
            item("Flash", { onControlClick(CameraQuickControl.FLASH) }) {
                val flash = resolveControlVisual(CameraQuickControl.FLASH, state, isIndonesian)
                Icon(flash.icon, "Flash", tint = if (flash.isActive) LiveGold else Color.White, modifier = Modifier.size(18.dp))
            }
            if (isVideo) {
                item("Stabilizer", { onControlClick(CameraQuickControl.STABILIZER) }) {
                    val tint = if (state.isStabilizationEnabled) LiveGold else Color.White
                    androidx.compose.foundation.Canvas(Modifier.size(width = 20.dp, height = 14.dp)) {
                        val line = androidx.compose.ui.graphics.drawscope.Stroke(1.6.dp.toPx())
                        val w = size.width
                        val h = size.height
                        drawRoundRect(
                            tint,
                            topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.12f),
                            size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.76f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                            style = line
                        )
                        drawCircle(tint, radius = 1.8.dp.toPx())
                        val arc = androidx.compose.ui.geometry.Size(w * 0.24f, h)
                        drawArc(tint, 110f, 140f, false, androidx.compose.ui.geometry.Offset.Zero, arc, style = line)
                        drawArc(tint, -70f, 140f, false, androidx.compose.ui.geometry.Offset(w * 0.76f, 0f), arc, style = line)
                    }
                }
            } else {
                item("Live", { onControlClick(CameraQuickControl.LIVE_PHOTO) }) {
                    val on = state.isLivePhotoEnabled
                    Icon(
                        Icons.Rounded.MotionPhotosOn,
                        "Live",
                        tint = if (on) LiveGold else Color.White,
                        modifier = Modifier.size(19.dp).then(if (on) Modifier else slash)
                    )
                }
                item("HDR", { onControlClick(CameraQuickControl.HDR_MODE) }) {
                    val on = resolveControlVisual(CameraQuickControl.HDR_MODE, state, isIndonesian).isActive
                    boxed("HDR", on, if (on) Modifier else slash)
                }
            }
            item("LUT", { onControlClick(CameraQuickControl.COLOR_FILTER) }) {
                boxed("LUT", resolveControlVisual(CameraQuickControl.COLOR_FILTER, state, isIndonesian).isActive, Modifier)
            }
            if (isVideo) {
                item("LOG", { onControlClick(CameraQuickControl.LOG_PROFILE) }) {
                    boxed("LOG", state.isLogProfileEnabled, Modifier)
                }
            }
            item(if (isIndonesian) "Kontrol" else "Controls", onOpenSettingsTray) {
                androidx.compose.foundation.Canvas(Modifier.size(width = 14.dp, height = 9.dp)) {
                    for (column in 0..2) for (row in 0..1) {
                        drawCircle(
                            Color.White,
                            radius = 1.7.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(
                                size.width * (0.12f + column * 0.38f),
                                size.height * (0.2f + row * 0.6f)
                            )
                        )
                    }
                }
            }
        }
    }
}
