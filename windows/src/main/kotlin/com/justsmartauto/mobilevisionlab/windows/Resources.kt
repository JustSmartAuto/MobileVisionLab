package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

/**
 * 图片从 jar 内的 classpath 资源加载（打包成 AppImage 后资源仍在 jar 里，
 * 所以用 classloader 取流，不依赖工作目录）。加载失败时返回 null，界面降级为只显示标题。
 */
private val imageCache = HashMap<String, ImageBitmap>()

private fun loadImage(path: String): ImageBitmap? {
    synchronized(imageCache) { imageCache[path]?.let { return it } }
    val bytes = object {}.javaClass.getResourceAsStream("/$path")?.use { it.readBytes() } ?: return null
    val bitmap = runCatching { Image.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull() ?: return null
    synchronized(imageCache) { imageCache[path] = bitmap }
    return bitmap
}

@Composable
fun rememberResourceImage(path: String): ImageBitmap? = remember(path) { loadImage(path) }
