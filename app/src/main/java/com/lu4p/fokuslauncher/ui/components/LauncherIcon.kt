package com.lu4p.fokuslauncher.ui.components

import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.lu4p.fokuslauncher.data.model.IconShape
import com.lu4p.fokuslauncher.data.model.LauncherFontScale
import com.lu4p.fokuslauncher.data.model.PhotoWallpaperOutlineWidthDp
import com.lu4p.fokuslauncher.ui.theme.LauncherIconGlowSpec
import com.lu4p.fokuslauncher.ui.theme.LocalLauncherFontScale
import com.lu4p.fokuslauncher.ui.theme.LocalLauncherIconGlow
import com.lu4p.fokuslauncher.ui.theme.LocalIconShape
import com.lu4p.fokuslauncher.ui.theme.LocalPhotoWallpaperOutlineWidthDp
import com.lu4p.fokuslauncher.ui.theme.launcherIconDp

/** Corner radius ratio for the user-selected squircle icon shape (system-like rounded square). */
private const val SQUIRCLE_CORNER_RATIO = 0.28f

/** How far the photo backdrop circle of an outlined [LauncherIcon] extends past its bounds. */
internal fun launcherIconBackdropPadding(outlineWidthDp: Float): Dp {
    if (outlineWidthDp <= 0f) return 0.dp
    val strength = (outlineWidthDp / PhotoWallpaperOutlineWidthDp.MAX).coerceIn(0f, 1f)
    return (3f + 10f * strength).dp
}

/**
 * [Icon] with size in **dp** scaled by [com.lu4p.fokuslauncher.ui.theme.LocalLauncherFontScale] so
 * icons follow the launcher font size setting.
 *
 * @param suppressGlow When true, skips the neon halo (flat icon on a busy background, etc.).
 * @param tint Icon color; when null, uses [LocalContentColor] without glow, or
 *     [MaterialTheme.colorScheme.onSurface] when glow is enabled so popups/menus match the theme.
 *     When glow is on and [tint] is non-null, halo layers use the same color as the glyph so
 *     secondary / variant tints are not ringed with the global accent halo.
 */
@Composable
fun LauncherIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    iconSize: Dp = 24.dp,
    suppressGlow: Boolean = false,
    outlined: Boolean = false,
) {
    LauncherIcon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
        iconSize = iconSize,
        suppressGlow = suppressGlow,
        outlined = outlined,
    )
}

@Composable
fun LauncherIcon(
    drawable: Drawable?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    iconSize: Dp = 24.dp,
    suppressGlow: Boolean = false,
    outlined: Boolean = false,
    /**
     * When true, always apply [tint] (used for Arcticons line icons whose alpha defines the
     * glyph). When false, only monochrome/vector adaptive layers are tinted.
     */
    forceTint: Boolean = false,
) {
    if (drawable == null) return
    val density = LocalDensity.current
    val iconShape = LocalIconShape.current

    val (painter, canTint) =
        remember(drawable, density, iconSize, forceTint, iconShape) {
            val sizePx = with(density) { iconSize.toPx() }.toInt().coerceAtLeast(1)

            var finalDrawable: Drawable = drawable
            var isAdaptive = false
            // True when the drawn bitmap must be clipped to a circle (adaptive
            // composites carrying their own painted background).
            var maskCircularBackground = false
            // User-selected shape override; when not AS_SHIPPED it clips every icon,
            // replacing the pack-drawn shape (square Material You tiles become round).
            val shapeOverride = iconShape
            // With forceTint, assume a plain vector glyph that needs launcher tinting.
            // Shape detection below refines this: a drawable carrying its own background
            // or a real monochrome layer must not inherit the assumption.
            var monochrome = forceTint

            if (drawable is android.graphics.drawable.AdaptiveIconDrawable) {
                isAdaptive = true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    drawable.monochrome?.let {
                        finalDrawable = it
                        monochrome = true
                    }
                }
                if (!monochrome && drawable.background == null) {
                    // Glyph-only adaptive icon (no painted background): draw just the
                    // foreground so the launcher chrome shows through around it.
                    // Packs with a painted background (Arcticons Material You) keep the
                    // full composite: the accent background color is part of the icon
                    // design and renders untinted via the forceTint=false path.
                    finalDrawable = drawable.foreground
                }
                if (finalDrawable === drawable && drawable.background != null) {
                    // Full adaptive composite with a painted background: clip to a
                    // circle like the system launcher shape so the icon reads as a
                    // round app icon instead of a raw square raster.
                    maskCircularBackground = true
                }
            } else if (drawable is android.graphics.drawable.VectorDrawable ||
                drawable.javaClass.name.contains("VectorDrawable")
            ) {
                monochrome = true
            }

            val bitmap =
                if (isAdaptive) {
                    // Zoom in to fill the safe zone. Adaptive icons are 108dp with a 72dp
                    // safe zone. To fill the space better, we scale up.
                    val scale = 1.42f
                    val drawSize = (sizePx * scale).toInt()
                    val bmp =
                        android.graphics.Bitmap.createBitmap(
                            sizePx,
                            sizePx,
                            android.graphics.Bitmap.Config.ARGB_8888
                        )
                    val canvas = android.graphics.Canvas(bmp)
                    val offset = (sizePx - drawSize) / 2
                    finalDrawable.setBounds(
                        offset,
                        offset,
                        sizePx - offset,
                        sizePx - offset
                    )
                    finalDrawable.draw(canvas)
                    if (maskCircularBackground || shapeOverride == IconShape.CIRCLE) {
                        // Circle-masking clipped composites: punch out the corners
                        // so the launcher shows its own chrome behind the icon shape.
                        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                        paint.xfermode = android.graphics.PorterDuffXfermode(
                                android.graphics.PorterDuff.Mode.DST_IN
                        )
                        val radius = sizePx / 2f
                        canvas.drawCircle(radius, radius, radius, paint)
                    } else if (shapeOverride == IconShape.SQUIRCLE) {
                        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                        paint.xfermode = android.graphics.PorterDuffXfermode(
                                android.graphics.PorterDuff.Mode.DST_IN
                        )
                        val corner = sizePx * SQUIRCLE_CORNER_RATIO
                        canvas.drawRoundRect(
                                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                                corner, corner, paint,
                        )
                    }
                    bmp
                } else {
                    val plain = finalDrawable.toBitmap(width = sizePx, height = sizePx)
                    when (shapeOverride) {
                        IconShape.CIRCLE -> {
                            val mask = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
                            val maskCanvas = android.graphics.Canvas(mask)
                            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                            paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                            val radius = sizePx / 2f
                            maskCanvas.drawCircle(radius, radius, radius, paint)
                            android.graphics.Canvas(plain).drawBitmap(mask, 0f, 0f, paint)
                        }
                        IconShape.SQUIRCLE -> {
                            val mask = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
                            val maskCanvas = android.graphics.Canvas(mask)
                            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                            paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                            val corner = sizePx * SQUIRCLE_CORNER_RATIO
                            maskCanvas.drawRoundRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), corner, corner, paint)
                            android.graphics.Canvas(plain).drawBitmap(mask, 0f, 0f, paint)
                        }
                        IconShape.AS_SHIPPED -> {}
                    }
                    plain
                }
            BitmapPainter(bitmap.asImageBitmap()) to monochrome
        }

    LauncherIcon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = if (canTint) tint else Color.Unspecified,
        iconSize = iconSize,
        suppressGlow = suppressGlow,
        outlined = outlined,
    )
}

@Composable
fun LauncherIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    iconSize: Dp = 24.dp,
    suppressGlow: Boolean = false,
    outlined: Boolean = false,
) {
    val glowSpec = LocalLauncherIconGlow.current
    val glow = if (suppressGlow) LauncherIconGlowSpec.None else glowSpec
    val resolvedTint =
        if (tint == Color.Unspecified) {
            Color.Unspecified
        } else {
            tint
                ?: if (glow.enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    LocalContentColor.current
                }
        }
    val haloTint =
        if (!glow.enabled) {
            Color.Transparent
        } else if (tint != null) {
            resolvedTint
        } else {
            glow.haloColor
        }
    val scaledSize = iconSize.launcherIconDp()
    if (!glow.enabled && !outlined) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            modifier = modifier.size(scaledSize),
            tint = resolvedTint,
        )
        return
    }
    val density = LocalDensity.current
    val fontBoost =
        LocalLauncherFontScale.current.coerceIn(LauncherFontScale.MIN, LauncherFontScale.MAX)
    // Stronger than earlier subtle bloom so icons visually match the bold text shadow.
    val blurRadiusPx = with(density) { (10f * fontBoost).dp.toPx() }
    val outlineWidthDpSetting = LocalPhotoWallpaperOutlineWidthDp.current
    val photoPillStrength =
        (outlineWidthDpSetting / PhotoWallpaperOutlineWidthDp.MAX).coerceIn(0f, 1f)
    val photoPillAlpha = 0.14f + 0.68f * photoPillStrength
    val photoPillPaddingPx =
        remember(outlineWidthDpSetting, density) {
            with(density) { launcherIconBackdropPadding(outlineWidthDpSetting).toPx() }
        }

    Box(
        modifier =
            modifier.size(scaledSize)
                .graphicsLayer { clip = false }
                .drawBehind {
                    if (outlined && outlineWidthDpSetting > 0f) {
                        drawCircle(
                            color = Color.Black.copy(alpha = photoPillAlpha),
                            radius = size.minDimension / 2f + photoPillPaddingPx,
                        )
                    }
                },
        contentAlignment = Alignment.Center
    ) {
        if (!outlined && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Icon(
                painter = painter,
                contentDescription = null,
                modifier =
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            clip = false
                            scaleX = 1.04f
                            scaleY = 1.04f
                            alpha = 0.28f
                            renderEffect =
                                BlurEffect(
                                    blurRadiusPx * 1.35f,
                                    blurRadiusPx * 1.35f,
                                    TileMode.Decal,
                                )
                        }
                        .clearAndSetSemantics {},
                tint = haloTint,
            )
            Icon(
                painter = painter,
                contentDescription = null,
                modifier =
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            clip = false
                            scaleX = 1.12f
                            scaleY = 1.12f
                            alpha = 0.5f
                            renderEffect =
                                BlurEffect(
                                    blurRadiusPx * 0.72f,
                                    blurRadiusPx * 0.72f,
                                    TileMode.Decal,
                                )
                        }
                        .clearAndSetSemantics {},
                tint = haloTint,
            )
        } else {
            Icon(
                painter = painter,
                contentDescription = null,
                modifier =
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            clip = false
                            scaleX = glow.outerScale
                            scaleY = glow.outerScale
                            alpha = glow.outerAlpha
                        }
                        .clearAndSetSemantics {},
                tint = haloTint,
            )
            Icon(
                painter = painter,
                contentDescription = null,
                modifier =
                    Modifier.fillMaxSize()
                        .graphicsLayer {
                            clip = false
                            scaleX = glow.midScale
                            scaleY = glow.midScale
                            alpha = glow.midAlpha
                        }
                        .clearAndSetSemantics {},
                tint = haloTint,
            )
        }
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            modifier =
                Modifier.fillMaxSize()
                    .graphicsLayer {
                        if (outlined && outlineWidthDpSetting > 0f) {
                            scaleX = 1.12f
                            scaleY = 1.12f
                        }
                    },
            tint = resolvedTint,
        )
    }
}
