package com.lu4p.fokuslauncher.data.repository

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.plus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Keeps a screen-sized snapshot of the current **system** wallpaper in memory.
 *
 * Why: the launcher window is transparent (`windowShowWallpaper` + transparent
 * `windowBackground`), so the recents snapshot of the launcher window contains no
 * wallpaper pixels and SystemUI substitutes a flat fallback color. Drawing the
 * wallpaper inside the window puts real pixels into the snapshot, so recents can
 * blur it like the stock launcher does.
 *
 * Decodes run on a dedicated single-threaded dispatcher so they never queue behind
 * other work. Reload is triggered by [WallpaperManager.addOnColorsChangedListener]
 * (fires on wallpaper swaps) and by explicit [refresh] calls from Activity resume,
 * which covers devices where the listener fires late.
 */
@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class LiveWallpaperRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val decodeContext = newSingleThreadContext("live-wallpaper-decode")
    private val scope = CoroutineScope(SupervisorJob() + decodeContext)
    private val refreshMutex = Mutex()

    private val _wallpaper = MutableStateFlow<ImageBitmap?>(null)

    /** Latest decoded wallpaper at screen resolution, or null until the first load ends. */
    val wallpaper: StateFlow<ImageBitmap?> = _wallpaper.asStateFlow()

    @Volatile
    private var listenerRegistered = false

    /** Idempotent. Performs the first decode and registers the change listener. */
    fun ensureStarted() {
        if (!listenerRegistered) {
            synchronized(this) {
                if (!listenerRegistered) {
                    runCatching {
                        val manager = WallpaperManager.getInstance(context)
                        manager.addOnColorsChangedListener(
                            { _, _ -> refresh() },
                            Handler(Looper.getMainLooper()),
                        )
                    }
                    listenerRegistered = true
                }
            }
        }
        refresh()
    }

    /** Queues a re-decode of the current system wallpaper. No-op when already queued. */
    fun refresh() {
        scope.launch { decodeLatest() }
    }

    private suspend fun decodeLatest() {
        refreshMutex.withLock {
            runCatching {
                val manager = WallpaperManager.getInstance(context)
                val drawable =
                    runCatching { manager.peekDrawable() }.getOrNull()
                        ?: manager.drawable
                        ?: return@runCatching

                val metrics = context.resources.displayMetrics
                if (metrics.widthPixels <= 0 || metrics.heightPixels <= 0) return@runCatching

                val bitmap = createBitmap(metrics.widthPixels, metrics.heightPixels)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, bitmap.width, bitmap.height)
                drawable.draw(canvas)

                publish(bitmap)
            }
        }
    }

    /**
     * Swaps the published bitmap. The old ImageBitmap is dropped for GC; the launcher
     * never recycles a bitmap that RenderThread may still reference.
     */
    private fun publish(bitmap: Bitmap) {
        _wallpaper.value = bitmap.asImageBitmap()
    }
}
