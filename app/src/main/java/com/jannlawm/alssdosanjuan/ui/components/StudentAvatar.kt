package com.jannlawm.alssdosanjuan.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jannlawm.alssdosanjuan.data.local.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private object AvatarBitmapCache {
    val cache = LruCache<String, ImageBitmap>(40)
}

@Composable
fun StudentAvatar(
    fullName: String,
    photoPath: String?,
    photoUrl: String?,
    size: Dp = 42.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedUrl = remember(photoPath, photoUrl) {
        val baseRoot = TokenManager(context).getBaseUrl()
            .substringBefore("/api/")
            .trimEnd('/')
        when {
            !photoPath.isNullOrBlank() -> {
                if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
                    photoPath
                } else {
                    "$baseRoot/${photoPath.trimStart('/')}"
                }
            }
            !photoUrl.isNullOrBlank() -> photoUrl
            else -> null
        }
    }

    var bitmap by remember(resolvedUrl) {
        mutableStateOf(resolvedUrl?.let { AvatarBitmapCache.cache.get(it) })
    }

    LaunchedEffect(resolvedUrl) {
        val target = resolvedUrl ?: return@LaunchedEffect
        if (AvatarBitmapCache.cache.get(target) != null) {
            bitmap = AvatarBitmapCache.cache.get(target)
            return@LaunchedEffect
        }
        val loaded = withContext(Dispatchers.IO) {
            try {
                val conn = (URL(target).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    doInput = true
                }
                conn.inputStream.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    decoded?.also { AvatarBitmapCache.cache.put(target, it) }
                }
            } catch (_: Exception) {
                null
            }
        }
        if (loaded != null) {
            bitmap = loaded
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.16f))
            .border(1.5.dp, accentColor.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val img = bitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initials = fullName
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .map { it.first().uppercaseChar() }
                .joinToString("")
                .ifBlank { "L" }
            Text(
                text = initials,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                fontSize = (size.value * 0.33f).sp
            )
        }
    }
}
