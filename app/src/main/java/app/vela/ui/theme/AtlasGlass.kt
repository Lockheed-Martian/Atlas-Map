package app.vela.ui.theme

import android.animation.ValueAnimator
import android.app.ActivityManager
import android.app.UiModeManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.descendants
import org.maplibre.android.maps.MapView
import kotlin.math.roundToInt

private const val GLASS_FRAME_MS = 40L
private const val HIGH_CONTRAST = "high_text_contrast_enabled"

@Composable
internal fun rememberAtlasContrast(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun enabled() = Settings.Secure.getInt(resolver, HIGH_CONTRAST, 0) == 1
    var high by remember(resolver) { mutableStateOf(enabled()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { high = enabled() }
        }
        resolver.registerContentObserver(Settings.Secure.getUriFor(HIGH_CONTRAST), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return (Build.VERSION.SDK_INT >= 34 && platformContrast()) || high
}

@RequiresApi(34)
@Composable
private fun platformContrast(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var high by remember(manager) { mutableStateOf((manager?.contrast ?: 0f) > 0f) }
    DisposableEffect(manager) {
        val listener = UiModeManager.ContrastChangeListener { high = it > 0f }
        manager?.addContrastChangeListener(context.mainExecutor, listener)
        onDispose { manager?.removeContrastChangeListener(listener) }
    }
    return high
}

/** Keep the ambient and cast shadows soft even over light roads. */
internal fun Modifier.atlasPanelShadow(shape: Shape) = shadow(
    elevation = 7.dp, shape = shape, clip = true,
    ambientColor = Color(0x56112035), spotColor = Color(0x6B101B2D),
)

/** The card owns its shape and content. Only the map bitmap underneath is blurred. */
@Composable
internal fun AtlasGlassCard(
    modifier: Modifier,
    shape: Shape,
    contentColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.atlasPanelShadow(shape), propagateMinConstraints = true) {
        AtlasGlass(Modifier.matchParentSize(), shape, panel = true) {}
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(content = content)
        }
    }
}

// A moving sheet updates the sampling rectangle without disposing the current PixelCopy.
private class GlassRegion {
    val bounds = Rect()
    var schedule: (() -> Unit)? = null

    fun moveTo(x: Int, y: Int, size: IntSize) {
        if (bounds.left == x && bounds.top == y && bounds.width() == size.width && bounds.height() == size.height) return
        bounds.set(x, y, x + size.width, y + size.height)
        schedule?.invoke()
    }
}

/** Samples just the map pixels beneath a floating control. MapLibre keeps its own render surface. */
@Composable
fun AtlasGlass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    panel: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val dark = isAppInDarkTheme()
    // Compose ignores blur on pre-Android 12 and software canvases.
    val solid = Build.VERSION.SDK_INT < 31 || !view.isHardwareAccelerated ||
        LocalAtlasHighContrast.current || isAppInAmoled() || !ValueAnimator.areAnimatorsEnabled() ||
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true ||
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true
    val region = remember(view) { GlassRegion() }
    val image = remember(view, solid) { mutableStateOf<ImageBitmap?>(null) }
    var source by remember(view) { mutableStateOf<Pair<MapView, SurfaceView>?>(null) }
    DisposableEffect(view, solid) {
        val root = view.rootView as? ViewGroup
        val layout = ViewTreeObserver.OnGlobalLayoutListener {
            if (!solid && source?.second?.isAttachedToWindow != true) {
                val map = root?.descendants?.filterIsInstance<MapView>()?.firstOrNull { it.isShown }
                val surface = map?.descendants?.filterIsInstance<SurfaceView>()?.firstOrNull()
                source = if (surface != null) map to surface else null
            }
        }
        if (!solid) {
            layout.onGlobalLayout()
            view.viewTreeObserver.addOnGlobalLayoutListener(layout)
        }
        onDispose {
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnGlobalLayoutListener(layout)
            source = null
        }
    }
    val sampleSpacing = with(LocalDensity.current) { 2.dp.toPx() }
    DisposableEffect(source, region, solid, sampleSpacing) {
        val activeSource = source
        if (solid || activeSource == null) {
            image.value = null
            onDispose {}
        } else {
            val (map, surface) = activeSource
            val handler = Handler(Looper.getMainLooper())
            val origin = IntArray(2)
            var active = true
            var copying = false
            var last = 0L
            val scheduled = java.util.concurrent.atomic.AtomicBoolean(false)
            val sample = Runnable {
                scheduled.set(false)
                if (!active || copying || !surface.isShown || view.windowVisibility != View.VISIBLE ||
                    !surface.holder.surface.isValid) return@Runnable
                surface.getLocationInWindow(origin)
                val bounds = region.bounds
                if (bounds.isEmpty) return@Runnable
                val area = Rect(bounds).apply { offset(-origin[0], -origin[1]) }
                if (!Rect(0, 0, surface.width, surface.height).contains(area)) return@Runnable
                val frame = surface.holder.surfaceFrame
                if (frame.isEmpty) return@Runnable
                val sx = frame.width().toFloat() / surface.width
                val sy = frame.height().toFloat() / surface.height
                area.set((area.left*sx).toInt(), (area.top*sy).toInt(), (area.right*sx).toInt(), (area.bottom*sy).toInt())
                if (area.isEmpty) return@Runnable
                // Keep several samples inside the blur radius even on low-density displays.
                val tile = Bitmap.createBitmap(
                    (bounds.width() / sampleSpacing).roundToInt().coerceIn(1, 384),
                    (bounds.height() / sampleSpacing).roundToInt().coerceIn(1, 384),
                    Bitmap.Config.ARGB_8888,
                )
                copying = true
                last = SystemClock.uptimeMillis()
                try {
                    PixelCopy.request(surface, area, tile, { status ->
                        copying = false
                        if (active && status == PixelCopy.SUCCESS) image.value = tile.asImageBitmap() else tile.recycle()
                    }, handler)
                } catch (_: IllegalArgumentException) {
                    copying = false
                    tile.recycle()
                }
            }
            // MapLibre dispatches these callbacks on the UI thread. A trailing request also
            // captures a settled camera when the last render was inside the throttle window.
            fun scheduleSample() {
                if (scheduled.compareAndSet(false, true)) {
                    val elapsed = SystemClock.uptimeMillis() - last
                    handler.postDelayed(sample, (GLASS_FRAME_MS - elapsed).coerceAtLeast(0L))
                }
            }
            val listener = MapView.OnDidFinishRenderingFrameListener { _, _, _ -> scheduleSample() }
            map.addOnDidFinishRenderingFrameListener(listener)
            region.schedule = ::scheduleSample
            scheduleSample()
            onDispose {
                region.schedule = null
                active = false
                handler.removeCallbacks(sample)
                map.removeOnDidFinishRenderingFrameListener(listener)
            }
        }
    }
    val base = MaterialTheme.colorScheme.surface
    val tint = AtlasControls.tint(dark, panel)
    // The top catches a little more light. All stops stay on the safe side of the
    // contrast floor, regardless of the map under the panel or the selected theme.
    val wash = remember(base, tint) {
        Brush.verticalGradient(
            0f to base.copy(alpha = tint + .13f),
            .3f to base.copy(alpha = tint),
            1f to base.copy(alpha = tint + .04f),
        )
    }
    // Narrow highlights at opposite corners follow the actual shape. Keep dark
    // sheets borderless, including where a horizontal carousel meets the edge.
    val rim = remember(dark, panel, solid, shape) {
        if (solid || (dark && panel)) Modifier else {
            val glint = Color.White.copy(alpha = if (dark) .19f else .78f)
            val shade = Color.Black.copy(alpha = if (dark) .1f else .06f)
            Modifier.border(.65.dp, Brush.linearGradient(
                0f to glint, .38f to Color.Transparent, .74f to shade, 1f to glint,
            ), shape)
        }
    }
    val limit = remember(dark) {
        ColorFilter.tint(AtlasControls.mapLimit, if (dark) BlendMode.Darken else BlendMode.Lighten)
    }
    Box(modifier.onGloballyPositioned {
        val position = it.positionInWindow()
        val x = position.x.roundToInt()
        val y = position.y.roundToInt()
        region.moveTo(x, y, it.size)
    }.clip(shape).background(base)) {
        if (!solid) {
            Canvas(Modifier.matchParentSize().blur(14.dp)) {
                image.value?.let {
                    drawImage(
                        it, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        filterQuality = FilterQuality.Medium, colorFilter = limit,
                    )
                }
            }
            Box(Modifier.matchParentSize().background(wash).then(rim))
        }
        content()
    }
}
