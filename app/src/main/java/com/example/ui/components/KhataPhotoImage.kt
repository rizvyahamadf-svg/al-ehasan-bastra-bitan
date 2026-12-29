package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.KhataPhotoEntity
import com.example.util.KhataImageCache

private sealed interface KhataImageState {
    data object Loading : KhataImageState
    data class Loaded(val bitmap: ImageBitmap) : KhataImageState
    data object Missing : KhataImageState
}

/**
 * Displays a Khata photo without blocking the main thread during scrolling or composition:
 * - Reads instant cache hits from [KhataImageCache] (in-memory LruCache).
 * - Checks file existence and decodes/downsamples local files on Dispatchers.IO.
 * - Falls back to built-in HTTP loading + downsampling cached in [KhataImageCache] for remote URLs.
 */
@Composable
fun KhataPhotoImage(
    photo: KhataPhotoEntity,
    contentDescription: String?,
    contentScale: ContentScale,
    maxSizePx: Int = KhataImageCache.THUMBNAIL_MAX_PX,
    modifier: Modifier = Modifier,
) {
    val key = remember(photo.syncId, maxSizePx, photo.updatedAt) {
        KhataImageCache.cacheKey(photo.syncId, maxSizePx, photo.updatedAt)
    }

    val initialState = remember(key) {
        val cached = KhataImageCache.get(key)
        if (cached != null) KhataImageState.Loaded(cached) else KhataImageState.Loading
    }

    val state by produceState<KhataImageState>(
        initialValue = initialState,
        key1 = key,
        key2 = photo.localPath,
        key3 = photo.remoteUrl,
    ) {
        if (value is KhataImageState.Loaded) return@produceState
        val useRgb565 = maxSizePx <= KhataImageCache.THUMBNAIL_MAX_PX
        val localBitmap = KhataImageCache.loadFromFile(
            cacheKey = key,
            localPath = photo.localPath,
            maxSizePx = maxSizePx,
            useRgb565 = useRgb565,
        )
        if (localBitmap != null) {
            value = KhataImageState.Loaded(localBitmap)
            return@produceState
        }
        val remoteUrl = photo.remoteUrl
        if (!remoteUrl.isNullOrBlank()) {
            val remoteBitmap = KhataImageCache.loadFromUrl(
                cacheKey = key,
                url = remoteUrl,
                maxSizePx = maxSizePx,
                useRgb565 = useRgb565,
            )
            value = if (remoteBitmap != null) {
                KhataImageState.Loaded(remoteBitmap)
            } else {
                KhataImageState.Missing
            }
        } else {
            value = KhataImageState.Missing
        }
    }

    when (val s = state) {
        is KhataImageState.Loaded -> {
            Image(
                bitmap = s.bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier,
            )
        }

        KhataImageState.Loading -> {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        KhataImageState.Missing -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.BrokenImage,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
