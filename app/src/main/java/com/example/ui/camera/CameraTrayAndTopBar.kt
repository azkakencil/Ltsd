package com.example.ui.camera

import com.example.camera.WatermarkStyle
import androidx.compose.material.icons.rounded.BrandingWatermark
import androidx.compose.material.icons.rounded.Add
import com.example.camera.StabilizerMode
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.mutableStateOf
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
import com.example.camera.ZoomCurve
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
    onStabilizerHold: () -> Unit,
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
            TopNavCapsule(state, isIndonesian, onControlClick, onOpenSettingsTray, onStabilizerHold)
        }
    }
}

/**
 * Kapsul navigasi kanan atas.
 * Video: Flash, Stabilizer, LUT, LOG, Kontrol. Foto/Potret: Malam, Flash, Live, HDR, LUT, Kontrol.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopNavCapsule(
    state: CameraUiState,
    isIndonesian: Boolean,
    onControlClick: (CameraQuickControl) -> Unit,
    onOpenSettingsTray: () -> Unit,
    onStabilizerHold: () -> Unit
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
                // Ketuk: nyala/mati. Tahan: pilih mode.
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 30.dp, height = 32.dp)
                        .clip(CircleShape)
                        .combinedClickable(
                            onClickLabel = "Stabilizer",
                            onLongClick = onStabilizerHold,
                            onClick = { onControlClick(CameraQuickControl.STABILIZER) }
                        )
                        .testTag("top_nav_Stabilizer")
                ) {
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

/** Tampilan satu kontrol cepat: ikon, label, nilai saat ini, dan status aktif. */
private data class ControlVisual(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val isActive: Boolean
)

private fun resolveControlVisual(
    control: CameraQuickControl,
    state: CameraUiState,
    isIndonesian: Boolean
): ControlVisual {
    fun text(id: String, en: String) = if (isIndonesian) id else en
    fun onOff(on: Boolean) = if (on) text("Aktif", "On") else text("Mati", "Off")
    val label = text(control.labelId, control.labelEn)
    fun toggle(icon: ImageVector, on: Boolean) = ControlVisual(icon, label, onOff(on), on)
    fun choice(icon: ImageVector, value: String, active: Boolean = false) =
        ControlVisual(icon, label, value, active)

    return when (control) {
        CameraQuickControl.NIGHT_MODE ->
            toggle(Icons.Rounded.NightsStay, state.extensionMode == CameraExtensionMode.NIGHT)
        CameraQuickControl.FLASH -> when (state.flashMode) {
            CameraFlashMode.OFF -> choice(Icons.Rounded.FlashOff, onOff(false))
            CameraFlashMode.AUTO -> choice(Icons.Rounded.FlashAuto, "Auto", true)
            CameraFlashMode.ON -> choice(Icons.Rounded.FlashOn, onOff(true), true)
            CameraFlashMode.TORCH -> choice(Icons.Rounded.FlashlightOn, text("Senter", "Torch"), true)
        }
        CameraQuickControl.HDR_MODE ->
            toggle(Icons.Rounded.HdrOn, state.extensionMode == CameraExtensionMode.HDR)
        CameraQuickControl.LIVE_PHOTO ->
            toggle(Icons.Rounded.MotionPhotosOn, state.isLivePhotoEnabled)
        CameraQuickControl.STABILIZER ->
            toggle(Icons.Rounded.VideoStable, state.isStabilizationEnabled)
        CameraQuickControl.COLOR_FILTER ->
            toggle(Icons.Rounded.Tonality, state.selectedLutId != null)
        CameraQuickControl.LOG_PROFILE ->
            toggle(Icons.Rounded.ShowChart, state.isLogProfileEnabled)
        CameraQuickControl.TIMER -> choice(
            Icons.Rounded.Timer,
            if (state.timerSeconds == 0) onOff(false) else "${state.timerSeconds}s",
            state.timerSeconds > 0
        )
        CameraQuickControl.EXPOSURE -> choice(
            Icons.Rounded.Exposure,
            if (state.exposureSteps > 0) "+${state.exposureSteps}" else "${state.exposureSteps}",
            state.exposureSteps != 0
        )
        CameraQuickControl.RATIO -> choice(Icons.Rounded.AspectRatio, state.aspectRatio.label)
        CameraQuickControl.RESOLUTION -> choice(
            Icons.Rounded.PhotoSizeSelectLarge,
            text(state.resolutionTier.labelId, state.resolutionTier.labelEn)
        )
        CameraQuickControl.GRID -> toggle(Icons.Rounded.GridOn, state.showGrid)
        CameraQuickControl.LEVEL -> toggle(Icons.Rounded.Straighten, state.showLevel)
        CameraQuickControl.FOCUS_LOCK ->
            toggle(if (state.aeAfLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, state.aeAfLocked)
        CameraQuickControl.FORMAT -> choice(Icons.Rounded.HighQuality, state.photoFormat.label)
        CameraQuickControl.FRAME_RATE -> choice(Icons.Rounded.Speed, "${state.frameRateFps} fps")
        CameraQuickControl.ZOOM_CURVE -> choice(
            Icons.Rounded.AutoFixHigh,
            text(state.zoomCurve.labelId, state.zoomCurve.labelEn)
        )
    }
}

private enum class TrayPage(val labelId: String, val labelEn: String) {
    HOME("Kontrol", "Controls"),
    FLASH("Flash", "Flash"),
    LIVE("Live", "Live"),
    RATIO("Rasio", "Ratio"),
    HDR("HDR", "HDR"),
    EXPOSURE("Eksposur", "Exposure"),
    GUIDE("Panduan", "Guides"),
    TOOLS("Alat", "Tools"),
    SETTINGS("Pengaturan", "Settings"),
    QUALITY("Kualitas", "Quality"),
    ABOUT("Tentang", "About"),
    STABILIZER("Stabilisasi", "Stabilizer"),
    WATERMARK("Watermark", "Watermark")
}

/** Panel kontrol: grid tombol bulat, tiap tombol membuka halaman pengaturannya sendiri. */
@Composable
fun CameraControlsTraySheet(
    state: CameraUiState,
    isIndonesian: Boolean,
    reduceBlur: Boolean,
    onControlClick: (CameraQuickControl) -> Unit,
    startAtStabilizer: Boolean,
    onStabilizerModeChange: (StabilizerMode) -> Unit,
    onToggleCrosshair: () -> Unit,
    onToggleHud: () -> Unit,
    onTogglePeaking: () -> Unit,
    onCustomZoomChange: (Float, Float) -> Unit,
    onEisSessionChange: (Int) -> Unit,
    onToggleLiveStab: () -> Unit,
    onScreenFlashChange: (Int) -> Unit,
    onToggleNoise: () -> Unit,
    onToggleGlass: () -> Unit,
    onExportConfig: () -> Unit,
    onImportConfig: () -> Unit,
    onVideoSizeChange: (Int) -> Unit,
    onToggleMirrorFront: () -> Unit,
    onToggleShutterHaptic: () -> Unit,
    onAntibandingChange: (Int) -> Unit,
    onFlashPulseChange: (Int) -> Unit,
    onFlashBlinksChange: (Int) -> Unit,
    onToggleHistogram: () -> Unit,
    onWatermarkChange: (WatermarkStyle) -> Unit,
    onFlashModeChange: (CameraFlashMode) -> Unit,
    onTimerChange: (Int) -> Unit,
    onAspectRatioChange: (CameraAspectRatio) -> Unit,
    onZoomCurveChange: (ZoomCurve) -> Unit,
    onExposureStepsChange: (Int) -> Unit,
    onExtensionModeChange: (CameraExtensionMode) -> Unit,
    onSaveModeChange: (CameraSaveMode) -> Unit,
    onToggleVolumeShutter: () -> Unit,
    onToggleLivePhotoAudio: () -> Unit,
    onLivePhotoDurationChange: (Int) -> Unit,
    onLivePhotoQualityChange: (LivePhotoQuality) -> Unit,
    onToggleLivePhotoSaveAsLive: () -> Unit,
    onToggleLivePhotoBatterySaver: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    fun text(id: String, en: String) = if (isIndonesian) id else en
    fun visual(control: CameraQuickControl) = resolveControlVisual(control, state, isIndonesian)
    val page = remember { mutableStateOf(if (startAtStabilizer) TrayPage.STABILIZER else TrayPage.HOME) }
    val current = page.value
    val isVideo = state.captureMode == CameraCaptureMode.VIDEO

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.fillMaxSize().clickable(onClick = onDismiss))
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = if (state.glassPanel && !reduceBlur) Color(0xB31A1D26) else IosSheetLite,
            border = BorderStroke(1.dp, Color.White.copy(alpha = if (state.glassPanel) 0.32f else 0.14f)),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(12.dp)
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .testTag("camera_controls_tray")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (current != TrayPage.HOME) {
                    Box(Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { page.value = TrayPage.HOME },
                            shape = CircleShape,
                            color = IosCardSurface,
                            modifier = Modifier.size(40.dp).align(Alignment.CenterStart)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, text("Kembali", "Back"), tint = Color.White)
                            }
                        }
                        Text(
                            text(current.labelId, current.labelEn).uppercase(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                when (current) {
                    TrayPage.HOME -> {
                        fun entry(target: TrayPage, icon: ImageVector, active: Boolean = false) =
                            TrayEntry(text(target.labelId, target.labelEn), icon, active) { page.value = target }
                        fun direct(control: CameraQuickControl) = visual(control).let {
                            TrayEntry(it.label, it.icon, it.isActive) { onControlClick(control) }
                        }
                        val entries = buildList {
                            val flash = visual(CameraQuickControl.FLASH)
                            add(entry(TrayPage.FLASH, flash.icon, flash.isActive))
                            if (isVideo) {
                                val stabilizer = visual(CameraQuickControl.STABILIZER)
                                add(TrayEntry(text("Stabilisasi", "Stabilizer"), stabilizer.icon, stabilizer.isActive) {
                                    page.value = TrayPage.STABILIZER
                                })
                            }
                            if (!isVideo) add(entry(TrayPage.LIVE, Icons.Rounded.MotionPhotosOn, state.isLivePhotoEnabled))
                            add(entry(TrayPage.RATIO, Icons.Rounded.AspectRatio))
                            if (!isVideo) add(entry(TrayPage.HDR, Icons.Rounded.HdrOn, state.extensionMode != CameraExtensionMode.OFF))
                            if (isVideo) add(entry(TrayPage.QUALITY, Icons.Rounded.HighQuality))
                            add(entry(TrayPage.EXPOSURE, Icons.Rounded.Exposure, state.exposureSteps != 0))
                            add(entry(TrayPage.GUIDE, Icons.Rounded.GridOn, state.showGrid || state.showLevel))
                            if (!isVideo) add(direct(CameraQuickControl.COLOR_FILTER))
                            add(entry(TrayPage.TOOLS, Icons.Rounded.AutoFixHigh))
                            if (!isVideo) add(direct(CameraQuickControl.RESOLUTION))
                            if (!isVideo) add(entry(TrayPage.WATERMARK, Icons.Rounded.BrandingWatermark, state.watermarkStyle != WatermarkStyle.OFF))
                            add(entry(TrayPage.SETTINGS, Icons.Rounded.Settings))
                            add(entry(TrayPage.ABOUT, Icons.Rounded.Info))
                        }
                        TrayGrid(entries)
                    }
                    TrayPage.FLASH -> {
                        TrayValue(visual(CameraQuickControl.FLASH).value)
                        val modes = if (isVideo) {
                            listOf(CameraFlashMode.OFF, CameraFlashMode.TORCH)
                        } else {
                            CameraFlashMode.entries.toList()
                        }
                        TrayOptions(
                            title = "Flash",
                            options = modes.map {
                                it to when (it) {
                                    CameraFlashMode.OFF -> text("Mati", "Off")
                                    CameraFlashMode.AUTO -> "Auto"
                                    CameraFlashMode.ON -> text("Nyala", "On")
                                    CameraFlashMode.TORCH -> text("Senter", "Torch")
                                }
                            },
                            selected = state.flashMode,
                            onSelect = onFlashModeChange
                        )
                        TrayOptions(
                            title = "Timer",
                            options = listOf(0 to text("Mati", "Off"), 3 to "3s", 5 to "5s", 10 to "10s"),
                            selected = state.timerSeconds,
                            onSelect = onTimerChange
                        )
                        if (!isVideo) {
                            TrayOptions(
                                title = text("Flash layar (kamera depan)", "Screen flash (front)"),
                                options = listOf(0 to text("Mati", "Off"), 1 to text("Putih", "White"), 2 to text("Hangat", "Warm")),
                                selected = state.screenFlash,
                                onSelect = onScreenFlashChange
                            )
                        }
                        if (!isVideo) {
                            TrayOptions(
                                title = text("Durasi senter (mode Nyala)", "Torch time (On mode)"),
                                options = listOf(0 to text("Biasa", "Normal"), 200 to "0.2s", 500 to "0.5s", 1000 to "1s"),
                                selected = state.flashPulseMs,
                                onSelect = onFlashPulseChange
                            )
                            if (state.flashPulseMs > 0) {
                                TrayOptions(
                                    title = text("Kedip", "Blink"),
                                    options = listOf(1 to "1×", 2 to "2×"),
                                    selected = state.flashBlinks,
                                    onSelect = onFlashBlinksChange
                                )
                            }
                        }
                    }
                    TrayPage.LIVE -> {
                        TrayValue(visual(CameraQuickControl.LIVE_PHOTO).value)
                        TrayToggle(text("Stabilisasi Live (gyro)", "Live stabilization (gyro)"), state.liveStabilization, isIndonesian, onToggleLiveStab)
                        TrayToggle("Live Photo", state.isLivePhotoEnabled, isIndonesian) {
                            onControlClick(CameraQuickControl.LIVE_PHOTO)
                        }
                        TrayOptions(
                            title = text("Durasi klip", "Clip length"),
                            options = listOf(2 to "2s", 3 to "3s", 4 to "4s"),
                            selected = state.livePhotoDurationSec,
                            onSelect = onLivePhotoDurationChange
                        )
                        TrayOptions(
                            title = text("Kualitas", "Quality"),
                            options = LivePhotoQuality.entries.map { it to text(it.labelId, it.labelEn) },
                            selected = state.livePhotoQuality,
                            onSelect = onLivePhotoQualityChange
                        )
                        TrayToggle(text("Rekam suara", "Record audio"), state.livePhotoAudioEnabled, isIndonesian, onToggleLivePhotoAudio)
                        TrayToggle(text("Simpan sebagai Live", "Save as Live"), state.livePhotoSaveAsLive, isIndonesian, onToggleLivePhotoSaveAsLive)
                        TrayToggle(text("Hemat baterai", "Battery saver"), state.livePhotoBatterySaver, isIndonesian, onToggleLivePhotoBatterySaver)
                    }
                    TrayPage.RATIO -> {
                        TrayValue(state.aspectRatio.label)
                        TrayOptions(
                            title = text("Rasio", "Ratio"),
                            options = CameraAspectRatio.entries.map { it to it.label },
                            selected = state.aspectRatio,
                            onSelect = onAspectRatioChange
                        )
                    }
                    TrayPage.HDR -> {
                        TrayValue(text(state.extensionMode.labelId, state.extensionMode.labelEn))
                        TrayOptions(
                            title = text("Mode foto", "Photo mode"),
                            options = CameraExtensionMode.entries.map { it to text(it.labelId, it.labelEn) },
                            selected = state.extensionMode,
                            onSelect = onExtensionModeChange
                        )
                    }
                    TrayPage.EXPOSURE -> {
                        TrayValue(visual(CameraQuickControl.EXPOSURE).value)
                        val range = state.selectedLens?.aeCompensationRange
                        if (range != null && range.lower < range.upper) {
                            Slider(
                                value = state.exposureSteps.toFloat(),
                                onValueChange = { onExposureStepsChange(it.roundToInt()) },
                                valueRange = range.lower.toFloat()..range.upper.toFloat(),
                                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = LiveGold)
                            )
                            TrayOptions(
                                title = "",
                                options = listOf(0 to "Reset"),
                                selected = state.exposureSteps,
                                onSelect = onExposureStepsChange
                            )
                        } else {
                            Text(text("Tidak didukung lensa ini", "Unsupported on this lens"), color = Color.White, fontSize = 12.sp)
                        }
                    }
                    TrayPage.WATERMARK -> {
                        TrayValue(text(state.watermarkStyle.labelId, state.watermarkStyle.labelEn))
                        TrayOptions(
                            title = text("Gaya", "Style"),
                            options = WatermarkStyle.entries.map { it to text(it.labelId, it.labelEn) },
                            selected = state.watermarkStyle,
                            onSelect = onWatermarkChange
                        )
                    }
                    TrayPage.GUIDE -> TrayGrid(
                        listOf(CameraQuickControl.GRID, CameraQuickControl.LEVEL, CameraQuickControl.FOCUS_LOCK).map { control ->
                            val item = visual(control)
                            TrayEntry(item.label, item.icon, item.isActive) { onControlClick(control) }
                        } + TrayEntry("Crosshair", Icons.Rounded.Add, state.showCrosshair, onToggleCrosshair) +
                            TrayEntry("Peaking", Icons.Rounded.AutoFixHigh, state.focusPeaking, onTogglePeaking)
                    )
                    TrayPage.TOOLS -> {
                        TrayOptions(
                            title = text("Kurva zoom", "Zoom curve"),
                            options = ZoomCurve.entries.map { it to text(it.labelId, it.labelEn) },
                            selected = state.zoomCurve,
                            onSelect = onZoomCurveChange
                        )
                        if (state.zoomCurve == ZoomCurve.CUSTOM) {
                            Text(text("Awal kurva", "Curve start"), color = Color.White, fontSize = 12.sp)
                            Slider(value = state.zoomY1, onValueChange = { onCustomZoomChange(it, state.zoomY2) }, valueRange = -0.3f..1.3f)
                            Text(text("Akhir kurva", "Curve end"), color = Color.White, fontSize = 12.sp)
                            Slider(value = state.zoomY2, onValueChange = { onCustomZoomChange(state.zoomY1, it) }, valueRange = -0.3f..1.3f)
                        }
                        TrayToggle("Histogram", state.showHistogram, isIndonesian, onToggleHistogram)
                        TrayToggle("HUD", state.showHud, isIndonesian, onToggleHud)
                    }
                    TrayPage.STABILIZER -> {
                        TrayValue(text(state.stabilizerMode.labelId, state.stabilizerMode.labelEn))
                        val selected = state.stabilizerMode
                        fun mode(value: StabilizerMode, label: String, icon: ImageVector) =
                            TrayEntry(label, icon, selected == value) { onStabilizerModeChange(value) }
                        TrayGrid(
                            listOf(
                                mode(StabilizerMode.STANDARD, "EIS", Icons.Rounded.VideoStable),
                                mode(StabilizerMode.SUPER, "Super", Icons.Rounded.AutoAwesome),
                                mode(StabilizerMode.GYRO, text("Halus", "Smooth"), Icons.Rounded.Speed),
                                TrayEntry("Horizon", Icons.Rounded.Straighten, selected.isHorizonLock) {
                                    onStabilizerModeChange(StabilizerMode.HORIZON_45)
                                },
                                mode(StabilizerMode.OFF, text("Mati", "Off"), Icons.Rounded.Close)
                            )
                        )
                        TrayOptions(
                            title = text("ID sesi EIS (eksperimen)", "EIS session ID (experimental)"),
                            options = listOf(0 to "Std", 0x8004 to "0x8004", 0x8021 to "0x8021", 0xF004 to "0xF004"),
                            selected = state.eisSessionType,
                            onSelect = onEisSessionChange
                        )
                        if (selected.isHorizonLock) {
                            TrayOptions(
                                title = "Horizon",
                                options = listOf(
                                    StabilizerMode.HORIZON_45 to "Level ±45°",
                                    StabilizerMode.HORIZON_360 to text("Kunci 360°", "360° Lock")
                                ),
                                selected = selected,
                                onSelect = onStabilizerModeChange
                            )
                            Text(
                                text("Gambar di-crop besar agar horizon tetap lurus.", "Heavy crop keeps the horizon level."),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    TrayPage.QUALITY -> {
                        TrayValue("${state.videoShortSide}p · ${state.frameRateFps} fps")
                        TrayOptions(
                            title = text("Ukuran rekaman", "Recording size"),
                            options = listOf(720 to "720p", 1080 to "1080p"),
                            selected = state.videoShortSide,
                            onSelect = onVideoSizeChange
                        )
                        TrayOptions(
                            title = "FPS",
                            options = listOf(30 to "30", 60 to "60"),
                            selected = state.frameRateFps,
                            onSelect = { if (it != state.frameRateFps) onControlClick(CameraQuickControl.FRAME_RATE) }
                        )
                    }
                    TrayPage.ABOUT -> {
                        val context = LocalContext.current
                        val version = remember {
                            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
                        }
                        TrayValue(context.applicationInfo.loadLabel(context.packageManager).toString())
                        Text(text("Versi $version", "Version $version"), color = Color.White, fontSize = 13.sp)
                    }
                    TrayPage.SETTINGS -> {
                        TrayOptions(
                            title = text("Anti kedip", "Anti-banding"),
                            options = listOf(3 to "Auto", 1 to "50 Hz", 2 to "60 Hz"),
                            selected = state.antibandingMode,
                            onSelect = onAntibandingChange
                        )
                        TrayToggle(text("Cermin kamera depan", "Mirror front camera"), state.mirrorFrontCamera, isIndonesian, onToggleMirrorFront)
                        TrayToggle(text("Getaran shutter", "Shutter haptic"), state.shutterHaptic, isIndonesian, onToggleShutterHaptic)
                        TrayToggle(text("Peredam bising mic", "Mic noise suppression"), state.noiseSuppression, isIndonesian, onToggleNoise)
                        TrayToggle(text("Panel kaca transparan", "Glass panel"), state.glassPanel, isIndonesian, onToggleGlass)
                        TrayOptions(
                            title = "Config",
                            options = listOf(1 to text("Ekspor", "Export"), 2 to text("Impor", "Import")),
                            selected = 0,
                            onSelect = { if (it == 1) onExportConfig() else onImportConfig() }
                        )
                        TrayOptions(
                            title = text("Simpan", "Save"),
                            options = listOf(
                                CameraSaveMode.LUT_AND_ORIGINAL to text("LUT + Asli", "LUT + Original"),
                                CameraSaveMode.LUT_ONLY to text("LUT saja", "LUT only"),
                                CameraSaveMode.ORIGINAL_ONLY to text("Asli saja", "Original only")
                            ),
                            selected = state.saveMode,
                            onSelect = onSaveModeChange
                        )
                        TrayToggle(text("Tombol volume sebagai shutter", "Volume button shutter"), state.volumeShutterEnabled, isIndonesian, onToggleVolumeShutter)
                        TrayOptions(
                            title = "Format",
                            options = CameraPhotoFormat.entries.map { it to it.label },
                            selected = state.photoFormat,
                            onSelect = { if (it != state.photoFormat) onControlClick(CameraQuickControl.FORMAT) }
                        )
                    }
                }
            }
        }
    }
}

private class TrayEntry(
    val label: String,
    val icon: ImageVector,
    val active: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun TrayGrid(entries: List<TrayEntry>) {
    entries.chunked(3).forEach { rowEntries ->
        Row(modifier = Modifier.fillMaxWidth()) {
            // Satu tombol sisa diletakkan di tengah.
            if (rowEntries.size == 1) Spacer(Modifier.weight(1f))
            rowEntries.forEach { entry ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = entry.onClick,
                        shape = CircleShape,
                        color = IosCardSurface,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.size(58.dp).testTag("tray_${entry.label}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(entry.icon, entry.label, tint = if (entry.active) LiveGold else Color.White, modifier = Modifier.size(25.dp))
                        }
                    }
                    Text(entry.label.uppercase(), color = if (entry.active) LiveGold else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            repeat(if (rowEntries.size == 1) 1 else 3 - rowEntries.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun TrayValue(value: String) {
    Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun <T> TrayOptions(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title.isNotEmpty()) Text(title.uppercase(), color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (value, label) ->
                Surface(
                    onClick = { onSelect(value) },
                    shape = CircleShape,
                    color = IosCardSurface,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        label,
                        color = if (value == selected) LiveGold else Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrayToggle(title: String, checked: Boolean, isIndonesian: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(IosCardSurface)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontSize = 13.sp)
        Text(
            if (checked) { if (isIndonesian) "Aktif" else "On" } else { if (isIndonesian) "Mati" else "Off" },
            color = if (checked) LiveGold else Color.White,
            fontSize = 13.sp
        )
    }
}
