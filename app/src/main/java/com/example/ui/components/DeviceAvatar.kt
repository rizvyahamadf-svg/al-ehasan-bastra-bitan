package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.KhataImageCache
import kotlin.math.abs

private val AvatarPalette = listOf(
    Color(0xFF0F5C4A), // Emerald
    Color(0xFF4338CA), // Indigo
    Color(0xFFB45309), // Amber
    Color(0xFF9F1239), // Rose
    Color(0xFF0369A1), // Sky
    Color(0xFF6D28D9), // Violet
    Color(0xFF0E7490), // Cyan
    Color(0xFF15803D), // Green
)

/**
 * Circular avatar that asynchronously decodes & caches a device user's Base64 profile photo
 * off the main UI thread via [KhataImageCache]. Shows a crisp colored initial circle fallback
 * when no photo is present or while loading.
 */
@Composable
fun DeviceAvatar(
    deviceId: String?,
    displayName: String,
    photoBase64: String?,
    updatedAt: Long,
    size: Dp = 36.dp,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    borderWidth: Dp = 0.8.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val safeName = displayName.trim()
    val initial = remember(safeName) {
        safeName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }
    val bgColor = remember(deviceId, safeName) {
        val seed = (deviceId?.takeIf { it.isNotBlank() } ?: safeName.ifBlank { "default" }).hashCode()
        AvatarPalette[abs(seed) % AvatarPalette.size]
    }
    val cacheKey = remember(deviceId, updatedAt, photoBase64?.length) {
        val idPart = deviceId?.takeIf { it.isNotBlank() } ?: "anon"
        KhataImageCache.avatarCacheKey(idPart, updatedAt)
    }

    val cachedInitial = remember(cacheKey) { KhataImageCache.get(cacheKey) }
    val bitmap by produceState<ImageBitmap?>(
        initialValue = cachedInitial,
        key1 = cacheKey,
        key2 = photoBase64,
    ) {
        if (photoBase64.isNullOrBlank()) {
            value = null
            return@produceState
        }
        val hit = KhataImageCache.get(cacheKey)
        if (hit != null) {
            value = hit
            return@produceState
        }
        value = KhataImageCache.loadFromBase64(
            cacheKey = cacheKey,
            base64 = photoBase64,
            maxSizePx = 200,
            useRgb565 = true,
        )
    }

    val fontSize = remember(size) { (size.value * 0.44f).coerceIn(8f, 26f).sp }

    Surface(
        modifier = modifier
            .clip(CircleShape),
        shape = CircleShape,
        color = bgColor,
        border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = contentDescription ?: safeName.ifBlank { "User avatar" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}
